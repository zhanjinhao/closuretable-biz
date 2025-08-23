package cn.addenda.biz.closuretable.entity;

import cn.addenda.mybatisbasemodel.simple.SimpleBaseModel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * (ClosureTable)实体类
 *
 * @author makejava
 * @since 2025-08-10 18:40:09
 */
@Setter
@Getter
@ToString
public class ClosureTable extends SimpleBaseModel implements Serializable {

  private static final long serialVersionUID = 862662166221519746L;

  private long id;

  private long ancestor;

  private long descendant;

  private int distance;

  public static ClosureTable of(long ancestor, long descendant, int distance) {
    ClosureTable closureTable = new ClosureTable();
    closureTable.setAncestor(ancestor);
    closureTable.setDescendant(descendant);
    closureTable.setDistance(distance);
    return closureTable;
  }

  public static ClosureTable of(long id, long ancestor, long descendant, int distance) {
    ClosureTable closureTable = new ClosureTable();
    closureTable.setId(id);
    closureTable.setAncestor(ancestor);
    closureTable.setDescendant(descendant);
    closureTable.setDistance(distance);
    return closureTable;
  }

  public static ClosureTable ofParam() {
    return new ClosureTable();
  }

}

