package cn.addenda.biz.closuretable.bo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class ClosureTableSplitBo {

  /**
   * 被拆分的节点
   */
  private long ancestor;

  /**
   * 继承节点
   */
  private long inheritor;

  /**
   * 拆分出来的新节点
   */
  private List<Long> newNodeList;

}
