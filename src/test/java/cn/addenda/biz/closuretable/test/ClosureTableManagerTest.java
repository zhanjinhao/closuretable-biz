package cn.addenda.biz.closuretable.test;

import cn.addenda.biz.closuretable.ClosureTableApplication;
import cn.addenda.biz.closuretable.bo.ClosureTableTreeBo;
import cn.addenda.biz.closuretable.entity.ClosureTable;
import cn.addenda.biz.closuretable.manager.ClosureTableManager;
import cn.addenda.component.base.collection.ArrayUtils;
import cn.addenda.component.base.jackson.util.JacksonUtils;
import cn.addenda.mybatisbasemodel.simple.SimpleBaseModel;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest(classes = ClosureTableApplication.class)
class ClosureTableManagerTest {

  @Autowired
  private ClosureTableManager closureTableManager;

  @Test
  void testBasicFlow() {
    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.insertLeaf(SimpleClosureTableEntity.of(1, 1));
    });


    //    1
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L), queryAncestorIdList(1));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.insertLeaf(SimpleClosureTableEntity.of(2, 1));
    });


    //    1
    //    |
    //    2
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L), queryAncestorIdList(2));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.insertLeaf(SimpleClosureTableEntity.of(3, 2));
    });


    //    1
    //    |
    //    2
    //    |
    //    3
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 3L), queryAncestorIdList(3));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.insertLeaf(SimpleClosureTableEntity.of(4, 1));
    });


    //    1
    //    | \
    //    2  4
    //    |
    //    3
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L), queryAncestorIdList(4));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.insertLeaf(SimpleClosureTableEntity.of(6, 2));
    });


    //    1
    //    | \
    //    2  4
    //    | \
    //    3  6
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 6L), queryAncestorIdList(6));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L), queryAncestorIdList(4));

    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.replaceParentOfLeafWithNew(SimpleClosureTableEntity.of(3, 5));
    });


    //    1
    //    | \
    //    2  4
    //    | \
    //    5  6
    //    |
    //    3
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 5L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 6L), queryAncestorIdList(6));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L), queryAncestorIdList(4));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.moveSubTree(2L, 4L);
    });


    //    1
    //     \
    //      4
    //      |
    //      2
    //      | \
    //      5  6
    //      |
    //      3
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L, 2L, 5L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L, 2L, 6L), queryAncestorIdList(6));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.moveSubTree(2L, 1L);
    });


    //    1
    //    | \
    //    2  4
    //    | \
    //    5  6
    //    |
    //    3
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 5L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 6L), queryAncestorIdList(6));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L), queryAncestorIdList(4));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.deleteNodeAndSubtree(2L);
    });


    //    1
    //     \
    //      4
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L), queryAncestorIdList(4));
  }


  @Test
  void testBatchBasicFlow() {
    SimpleBaseModel.runWithUser("zhangsan", () -> {
      List<SimpleClosureTableEntity> list = ArrayUtils.asArrayList(
              SimpleClosureTableEntity.of(1, 1), SimpleClosureTableEntity.of(10, 10));
      closureTableManager.batchInsertLeaf(list);
    });


    //    1     10
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L), queryAncestorIdList(1));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L), queryAncestorIdList(10));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      List<SimpleClosureTableEntity> list = ArrayUtils.asArrayList(
              SimpleClosureTableEntity.of(2, 1), SimpleClosureTableEntity.of(20, 10));
      closureTableManager.batchInsertLeaf(list);
    });


    //    1     10
    //    |     |
    //    2     20
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L), queryAncestorIdList(2));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L), queryAncestorIdList(20));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      List<SimpleClosureTableEntity> list = ArrayUtils.asArrayList(
              SimpleClosureTableEntity.of(3, 2), SimpleClosureTableEntity.of(30, 20));
      closureTableManager.batchInsertLeaf(list);
    });


    //    1     10
    //    |     |
    //    2     20
    //    |     |
    //    3     30
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 30L), queryAncestorIdList(30));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      List<SimpleClosureTableEntity> list = ArrayUtils.asArrayList(
              SimpleClosureTableEntity.of(4, 1), SimpleClosureTableEntity.of(40, 10));
      closureTableManager.batchInsertLeaf(list);
    });


    //    1         10
    //    | \       | \
    //    2  4      20  40
    //    |         |
    //    3         30
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L), queryAncestorIdList(4));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 30L), queryAncestorIdList(30));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 40L), queryAncestorIdList(40));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      List<SimpleClosureTableEntity> list = ArrayUtils.asArrayList(
              SimpleClosureTableEntity.of(6, 2), SimpleClosureTableEntity.of(60, 20));
      closureTableManager.batchInsertLeaf(list);
    });


    //    1        10
    //    | \      | \
    //    2  4     20  40
    //    | \      | \
    //    3  6     30  60
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 6L), queryAncestorIdList(6));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L), queryAncestorIdList(4));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 30L), queryAncestorIdList(30));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 60L), queryAncestorIdList(60));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 40L), queryAncestorIdList(40));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      List<SimpleClosureTableEntity> list = ArrayUtils.asArrayList(
              SimpleClosureTableEntity.of(3, 5), SimpleClosureTableEntity.of(30, 50));
      closureTableManager.batchReplaceParentOfLeafWithNew(list);
    });


    //    1        10
    //    | \      |  \
    //    2  4     20  40
    //    | \      |  \
    //    5  6     50  60
    //    |        |
    //    3        30
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 5L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 6L), queryAncestorIdList(6));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L), queryAncestorIdList(4));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 50L, 30L), queryAncestorIdList(30));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 60L), queryAncestorIdList(60));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 40L), queryAncestorIdList(40));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.moveSubTree(2L, 4L);
    });


    //    1             10
    //     \            |  \
    //      4           20  40
    //      |           |  \
    //      2           50  60
    //      | \         |
    //      5  6        30
    //      |
    //      3
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L, 2L, 5L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L, 2L, 6L), queryAncestorIdList(6));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 50L, 30L), queryAncestorIdList(30));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 60L), queryAncestorIdList(60));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 40L), queryAncestorIdList(40));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.moveSubTree(2L, 1L);
    });


    //    1               10
    //    | \             |  \
    //    2  4            20  40
    //    | \             |  \
    //    5  6            50  60
    //    |               |
    //    3               30
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 5L, 3L), queryAncestorIdList(3));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 2L, 6L), queryAncestorIdList(6));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L), queryAncestorIdList(4));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 50L, 30L), queryAncestorIdList(30));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 60L), queryAncestorIdList(60));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 40L), queryAncestorIdList(40));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.deleteNodeAndSubtree(2L);
    });

    //    1                10
    //     \               |  \
    //      4              20  40
    //                     |  \
    //                     50  60
    //                     |
    //                     30
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1L, 4L), queryAncestorIdList(4));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 50L, 30L), queryAncestorIdList(30));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 20L, 60L), queryAncestorIdList(60));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(10L, 40L), queryAncestorIdList(40));
  }


  private List<Long> queryAncestorIdList(long id) {
    List<ClosureTable> closureTableList = closureTableManager.queryAncestorListOfNode(id);
    return closureTableList.stream().map(ClosureTable::getAncestor).collect(Collectors.toList());
  }


  @Test
  void testBatchInsertParentNodeOfLeafNode() {
    SimpleBaseModel.runWithUser("zhangsan", () -> {
      List<SimpleClosureTableEntity> list = ArrayUtils.asArrayList(SimpleClosureTableEntity.of(100, 100));
      closureTableManager.batchInsertLeaf(list);
    });

    // 100
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(100L), queryAncestorIdList(100));

    SimpleBaseModel.runWithUser("zhangsan", () -> {
      List<SimpleClosureTableEntity> list = ArrayUtils.asArrayList(SimpleClosureTableEntity.of(100, 101));
      closureTableManager.batchReplaceParentOfLeafWithNew(list);
    });

    // 101
    //  |
    // 100
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(101L, 100L), queryAncestorIdList(100));
  }


  @Test
  void testQueryTreeRootedByNode() {
    ClosureTableTreeBo closureTableTreeBo = closureTableManager.queryTreeRootedByNode(1L);
    System.out.println(JacksonUtils.toStr(closureTableTreeBo));
  }

}
