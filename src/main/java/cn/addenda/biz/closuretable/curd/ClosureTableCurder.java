package cn.addenda.biz.closuretable.curd;

import cn.addenda.biz.closuretable.entity.ClosureTable;
import cn.addenda.biz.closuretable.mapper.ClosureTableMapper;
import cn.addenda.component.base.collection.BatchUtils;
import cn.addenda.component.mybatis.helper.BatchDmlHelper;
import cn.addenda.mybatisbasemodel.simple.SimpleBaseModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * (ClosureTable)业务层
 *
 * @author addenda
 * @since 2025-08-10 19:14:28
 */
@Component
public class ClosureTableCurder {

  @Autowired
  private ClosureTableMapper closureTableMapper;

  @Autowired
  private BatchDmlHelper batchDmlHelper;

  public int insert(ClosureTable closureTable) {
    return closureTableMapper.insert(closureTable);
  }

  public int updateById(ClosureTable closureTable) {
    return closureTableMapper.updateById(closureTable);
  }

  public int deleteById(Long id) {
    return closureTableMapper.deleteById(id);
  }

  public void batchInsert(List<ClosureTable> closureTableList) {
    if (CollectionUtils.isEmpty(closureTableList)) {
      return;
    }
    closureTableList.removeIf(Objects::isNull);
    batchDmlHelper.batch(ClosureTableMapper.class, closureTableList,
            (mapper, closureTable) -> {
              mapper.insert(closureTable);
            });
  }

  public void batchUpdateById(List<ClosureTable> closureTableList) {
    if (CollectionUtils.isEmpty(closureTableList)) {
      return;
    }
    closureTableList.removeIf(Objects::isNull);
    batchDmlHelper.batch(ClosureTableMapper.class, closureTableList,
            (mapper, closureTable) -> {
              mapper.updateById(closureTable);
            });
  }

  public void batchDeleteById(List<Long> idList) {
    if (CollectionUtils.isEmpty(idList)) {
      return;
    }
    idList.removeIf(Objects::isNull);
    batchDmlHelper.batch(ClosureTableMapper.class, idList,
            (mapper, id) -> {
              mapper.deleteById(id);
            });
  }

  public List<ClosureTable> queryByDescendantList(List<Long> descendantList) {
    if (CollectionUtils.isEmpty(descendantList)) {
      return new ArrayList<>();
    }
    return BatchUtils.applyListInBatches(descendantList, s -> closureTableMapper.queryByDescendantList(s));
  }

  public void deleteNodeAndSubtree(Long id) {
    closureTableMapper.deleteNodeAndSubtree(id);
  }

  public void detachSubTree(Long moved) {
    closureTableMapper.detachSubTree(moved);
  }

  public void mountSubTree(Long moved, Long mounted) {
    String userId = SimpleBaseModel.peekUser();
    closureTableMapper.mountSubTree(moved, mounted, userId);
  }

  public List<ClosureTable> queryByDescendant(Long id) {
    return closureTableMapper.queryByDescendant(id);
  }

  public List<ClosureTable> queryByAncestor(Long id) {
    return closureTableMapper.queryByAncestor(id);
  }

  public void deleteAll() {
    closureTableMapper.deleteByEntity(ClosureTable.ofParam());
  }

  public void rebuildTable() {
    String userId = SimpleBaseModel.peekUser();
    closureTableMapper.rebuildTable(null, userId);
  }

  public void deleteByIdList(List<Long> idList) {
    if (CollectionUtils.isEmpty(idList)) {
      return;
    }
    closureTableMapper.deleteByIdList(idList);
  }

  public void rebuildTable(List<Long> idList) {
    String userId = SimpleBaseModel.peekUser();
    closureTableMapper.rebuildTable(idList, userId);
  }

}
