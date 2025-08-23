package cn.addenda.biz.closuretable.test;

import cn.addenda.biz.closuretable.entity.ClosureTableCapable;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class SimpleClosureTableEntity implements ClosureTableCapable {

  private long id;

  private long parentId;

  @Override
  public long _getParentId() {
    return parentId;
  }

  @Override
  public long _getId() {
    return id;
  }

  public static SimpleClosureTableEntity of(long id, long parentId) {
    SimpleClosureTableEntity simpleClosureTableEntity = new SimpleClosureTableEntity();
    simpleClosureTableEntity.setId(id);
    simpleClosureTableEntity.setParentId(parentId);
    return simpleClosureTableEntity;
  }

}
