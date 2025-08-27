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
      closureTableManager.insertLeaf(SimpleClosureTableEntity.of(1000, 1000));
    });


    //    1000
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L), queryAncestorIdList(1000));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.insertLeaf(SimpleClosureTableEntity.of(2000, 1000));
    });


    //    1000
    //    |
    //    2000
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 2000L), queryAncestorIdList(2000));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.insertLeaf(SimpleClosureTableEntity.of(3000, 2000));
    });


    //    1000
    //    |
    //    2000
    //    |
    //    3000
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 2000L, 3000L), queryAncestorIdList(3000));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.insertLeaf(SimpleClosureTableEntity.of(4000, 1000));
    });


    //    1000
    //    |   \
    //    2000  4000
    //    |
    //    3000
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 2000L, 3000L), queryAncestorIdList(3000));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 4000L), queryAncestorIdList(4000));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.insertLeaf(SimpleClosureTableEntity.of(6000, 2000));
    });


    //    1000
    //    |   \
    //    2000  4000
    //    |   \
    //    3000  6000
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 2000L, 3000L), queryAncestorIdList(3000));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 2000L, 6000L), queryAncestorIdList(6000));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 4000L), queryAncestorIdList(4000));

    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.replaceParentOfLeafWithNew(SimpleClosureTableEntity.of(3000, 5000));
    });


    //    1000
    //    |   \
    //    2000  4000
    //    |   \
    //    5000  6000
    //    |
    //    3000
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 2000L, 5000L, 3000L), queryAncestorIdList(3000));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 2000L, 6000L), queryAncestorIdList(6000));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 4000L), queryAncestorIdList(4000));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.moveSubTree(2000L, 4000L);
    });


    //    1000
    //     \
    //      4000
    //      |
    //      2000
    //      |   \
    //      5000  6000
    //      |
    //      3000
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 4000L, 2000L, 5000L, 3000L), queryAncestorIdList(3000));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 4000L, 2000L, 6000L), queryAncestorIdList(6000));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.moveSubTree(2000L, 1000L);
    });


    //    1000
    //    | \
    //    2000  4000
    //    |   \
    //    5000  6000
    //    |
    //    3000
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 2000L, 5000L, 3000L), queryAncestorIdList(3000));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 2000L, 6000L), queryAncestorIdList(6000));
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 4000L), queryAncestorIdList(4000));


    SimpleBaseModel.runWithUser("zhangsan", () -> {
      closureTableManager.deleteNodeAndSubtree(2000L);
    });


    //    1000
    //     \
    //      4000
    Assertions.assertIterableEquals(ArrayUtils.asArrayList(1000L, 4000L), queryAncestorIdList(4000));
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
