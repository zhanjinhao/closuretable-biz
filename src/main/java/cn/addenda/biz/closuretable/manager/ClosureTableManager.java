package cn.addenda.biz.closuretable.manager;

import cn.addenda.biz.closuretable.bo.ClosureTableTreeBo;
import cn.addenda.biz.closuretable.curd.ClosureTableCurder;
import cn.addenda.biz.closuretable.entity.ClosureTable;
import cn.addenda.biz.closuretable.entity.ClosureTableCapable;
import cn.addenda.component.base.collection.ArrayUtils;
import cn.addenda.component.base.collection.BatchUtils;
import cn.addenda.component.base.pojo.Binary;
import cn.addenda.component.transaction.PlatformTransactionHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class ClosureTableManager {

  @Autowired
  private ClosureTableCurder closureTableCurder;

  @Autowired
  private PlatformTransactionHelper platformTransactionHelper;

  public <T extends ClosureTableCapable> void insertLeaf(T closureTableCapable) {
    batchInsertLeaf(ArrayUtils.asArrayList(closureTableCapable));
  }

  /**
   * 新增叶子节点。
   */
  public <T extends ClosureTableCapable> void batchInsertLeaf(
          List<T> closureTableCapableList) {
    if (CollectionUtils.isEmpty(closureTableCapableList)) {
      return;
    }
    List<ClosureTable> insertList = BatchUtils.applyListInBatches(
            closureTableCapableList, this::generateClosureTableForBatchInsertLeaf);
    platformTransactionHelper.doTransaction(() -> {
      closureTableCurder.batchInsert(insertList);
    });
  }

  private <T extends ClosureTableCapable> List<ClosureTable> generateClosureTableForBatchInsertLeaf(
          List<T> closureTableCapableList) {
    // 父节点ID集合
    List<Long> ancestorList = closureTableCapableList.stream()
            .map(ClosureTableCapable::_getParentId).collect(Collectors.toList());
    // 父节点 -> ClosureTable
    List<ClosureTable> closureTableDbList = closureTableCurder.queryByDescendantList(ancestorList);
    Map<Long, List<ClosureTable>> closureTableDbGroupByDescendant = closureTableDbList.stream()
            .collect(Collectors.groupingBy(ClosureTable::getDescendant));

    List<ClosureTable> insertList = new ArrayList<>();
    for (T closureTableCapable : closureTableCapableList) {
      insertList.add(ClosureTable.of(
              closureTableCapable._getId(),
              closureTableCapable._getId(), 0));
      List<ClosureTable> closureTableDbSubList = closureTableDbGroupByDescendant.get(closureTableCapable._getParentId());
      if (closureTableDbSubList != null && !closureTableDbSubList.isEmpty()) {
        for (ClosureTable closureTableDb : closureTableDbSubList) {
          insertList.add(ClosureTable.of(
                  closureTableDb.getAncestor(),
                  closureTableCapable._getId(),
                  closureTableDb.getDistance() + 1));
        }
      }
    }

    return insertList;
  }

  public <T extends ClosureTableCapable> void replaceParentOfLeafWithNew(T closureTableCapable) {
    batchReplaceParentOfLeafWithNew(ArrayUtils.asArrayList(closureTableCapable));
  }

  /**
   * 插入并替换叶子节点的父节点。
   *
   * @param closureTableCapableList ClosureTableCapable的_getId()是已存在的叶子节点；ClosureTableCapable的_getParentId()是新节点
   */
  public <T extends ClosureTableCapable> void batchReplaceParentOfLeafWithNew(
          List<T> closureTableCapableList) {
    if (CollectionUtils.isEmpty(closureTableCapableList)) {
      return;
    }

    List<ClosureTable> insertList = new ArrayList<>();
    List<ClosureTable> updateList = new ArrayList<>();
    BatchUtils.acceptListInBatches(closureTableCapableList, subClosureTableList -> {
      Binary<List<ClosureTable>, List<ClosureTable>> binary =
              generateClosureTableForBatchReplaceParentOfLeafWithNew(subClosureTableList);
      insertList.addAll(binary.getF1());
      updateList.addAll(binary.getF2());
    });

    platformTransactionHelper.doTransaction(() -> {
      closureTableCurder.batchInsert(insertList);
      closureTableCurder.batchUpdateById(updateList);
    });
  }

  private <T extends ClosureTableCapable> Binary<List<ClosureTable>, List<ClosureTable>> generateClosureTableForBatchReplaceParentOfLeafWithNew(
          List<T> closureTableCapableList) {
    // 叶子节点集合
    List<Long> descendantList = closureTableCapableList.stream()
            .map(ClosureTableCapable::_getId)
            .collect(Collectors.toList());
    // 叶子节点 -> ClosureTableCapable
    Map<Long, T> descendantIdentifyMap = closureTableCapableList.stream()
            .collect(Collectors.toMap(ClosureTableCapable::_getId, a -> a));

    // select * from t_closure_table where descendant in () and descendant != ancestor
    List<ClosureTable> closureTableListDb = closureTableCurder.queryByDescendantList(descendantList);
    closureTableListDb.removeIf(a -> Objects.equals(a.getAncestor(), a.getDescendant()));
    Map<Long, List<ClosureTable>> closureTableGroupDb
            = closureTableListDb.stream().collect(Collectors.groupingBy(ClosureTable::getDescendant));

    List<ClosureTable> insertList = new ArrayList<>();
    List<ClosureTable> updateList = new ArrayList<>();

    for (Long descendant : descendantList) {
      // 一个节点的数据
      List<ClosureTable> closureTableSubListDb = closureTableGroupDb.get(descendant);
      ClosureTableCapable closureTableCapable = descendantIdentifyMap.get(descendant);

      // 处理新增节点（都不是叶子节点）
      insertList.add(ClosureTable.of(
              closureTableCapable._getParentId(),
              closureTableCapable._getParentId(), 0));
      if (closureTableSubListDb != null) {
        for (ClosureTable closureTableDb : closureTableSubListDb) {
          insertList.add(ClosureTable.of(
                  closureTableDb.getAncestor(),
                  closureTableCapable._getParentId(),
                  closureTableDb.getDistance()));
        }
      }

      // 处理原节点（都是叶子节点）
      insertList.add(ClosureTable.of(
              closureTableCapable._getParentId(),
              descendant, 1));
      if (closureTableSubListDb != null) {
        for (ClosureTable closureTableDb : closureTableSubListDb) {
          updateList.add(ClosureTable.of(
                  closureTableDb.getId(),
                  closureTableDb.getAncestor(),
                  closureTableDb.getDescendant(),
                  closureTableDb.getDistance() + 1));
        }
      }
    }

    return Binary.of(insertList, updateList);
  }

  /**
   * 删除节点及以节点为根的子树
   */
  public void deleteNodeAndSubtree(long id) {
    platformTransactionHelper.doTransaction(() -> {
      closureTableCurder.deleteNodeAndSubtree(id);
    });
  }

  /**
   * 移动节点。
   * 1、分离子树（删除子树节点与所有父节点的关系）
   * 2、分离出来的子树挂载到指定节点上
   *
   * @param moved   被移动的节点
   * @param mounted 挂载的节点
   */
  public void moveSubTree(long moved, long mounted) {
    platformTransactionHelper.doTransaction(() -> {
      closureTableCurder.detachSubTree(moved);
      closureTableCurder.mountSubTree(moved, mounted);
    });
  }

  /**
   * 查询节点以及节点的ancestor
   *
   * @param id 节点ID
   * @return 按distance降序排序，即：从根到节点
   */
  public List<ClosureTable> queryAncestorListOfNode(long id) {
    List<ClosureTable> closureTableList = closureTableCurder.queryByDescendant(id);
    closureTableList.sort(Comparator.comparing(ClosureTable::getDistance).reversed());
    return closureTableList;
  }

  /**
   * 查询节点以及节点的子树
   *
   * @param id 节点ID
   */
  public ClosureTableTreeBo queryTreeRootedByNode(long id) {
    // 以ID为树根的树的全部节点
    List<ClosureTable> closureTableListOfNode = closureTableCurder.queryByAncestor(id);
    List<Long> descendantIdList = closureTableListOfNode.stream().map(ClosureTable::getDescendant).collect(Collectors.toList());
    // 与父节点距离为1的节点
    List<ClosureTable> closureTableList = closureTableCurder.queryByDescendantList(descendantIdList);
    Map<Long, List<ClosureTable>> closureTableGroupByAncestor = closureTableList.stream()
            .filter(a -> Objects.equals(1, a.getDistance()))
            .collect(Collectors.groupingBy(ClosureTable::getAncestor));

    Queue<ClosureTableTreeBo> queue = new ArrayDeque<>();

    ClosureTableTreeBo closureTableTreeBo = new ClosureTableTreeBo();
    closureTableTreeBo.setId(id);
    queue.add(closureTableTreeBo);

    while (!queue.isEmpty()) {
      ClosureTableTreeBo poll = queue.poll();
      List<ClosureTable> closureTableSubList = closureTableGroupByAncestor.get(poll.getId());
      if (closureTableSubList != null) {
        for (ClosureTable closureTable : closureTableSubList) {
          ClosureTableTreeBo closureTableTreeBo1 = new ClosureTableTreeBo();
          closureTableTreeBo1.setId(closureTable.getDescendant());
          poll.addChild(closureTableTreeBo1);
          queue.offer(closureTableTreeBo1);
        }
      }
    }

    return closureTableTreeBo;
  }

  /**
   * 重构闭包表
   */
  public void rebuildClosureTable() {
    platformTransactionHelper.doTransaction(() -> {
      closureTableCurder.deleteAll();
      closureTableCurder.rebuildTable();
    });
  }

  /**
   * 重构闭包表
   */
  public void rebuildClosureTable(List<Long> idList) {
    platformTransactionHelper.doTransaction(() -> {
      closureTableCurder.deleteByIdList(idList);
      closureTableCurder.rebuildTable(idList);
    });
  }

}
