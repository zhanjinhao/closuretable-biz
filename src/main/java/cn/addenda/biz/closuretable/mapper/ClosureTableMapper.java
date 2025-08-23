package cn.addenda.biz.closuretable.mapper;

import cn.addenda.biz.closuretable.entity.ClosureTable;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * (ClosureTable)表数据库访问层
 *
 * @author addenda
 * @since 2025-08-10 18:40:30
 */
public interface ClosureTableMapper {
  /**
   * 新增数据
   */
  int insert(ClosureTable closureTable);

  /**
   * 按ID更新数据
   */
  int updateById(ClosureTable closureTable);

  /**
   * 按ID删除数据
   */
  int deleteById(@Param("id") Long id);

  /**
   * 按实体类删除数据
   */
  int deleteByEntity(ClosureTable closureTable);

  /**
   * 按实体类查询数据
   */
  List<ClosureTable> queryByEntity(ClosureTable closureTable);

  /**
   * 按ID查询数据
   */
  ClosureTable queryById(@Param("id") Long id);

  /**
   * 按ID集合查询数据
   */
  List<ClosureTable> queryByIdList(@Param("idList") List<Long> idList);

  /**
   * 按实体类计数数据
   */
  Long countByEntity(ClosureTable closureTable);

  /**
   * @param descendantList 子孙节点
   */
  List<ClosureTable> queryByDescendantList(@Param("descendantList") List<Long> descendantList);

  void deleteNodeAndSubtree(@Param("id") Long id);

  void detachSubTree(@Param("id") Long id);

  void mountSubTree(@Param("moved") Long moved, @Param("mounted") Long mounted, @Param("userId") String userId);

  List<ClosureTable> queryByDescendant(@Param("descendant") Long descendant);

  List<ClosureTable> queryByAncestor(@Param("ancestor") Long id);

  void rebuildTable(@Param("idList") List<Long> idList, @Param("userId") String userId);

  void deleteByIdList(@Param("idList") List<Long> idList);

}
