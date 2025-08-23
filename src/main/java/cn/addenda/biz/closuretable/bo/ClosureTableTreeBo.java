package cn.addenda.biz.closuretable.bo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@ToString
public class ClosureTableTreeBo {

  /**
   * 节点ID
   */
  private long id;

  /**
   * 子孙节点
   */
  private List<ClosureTableTreeBo> children = new ArrayList<>();

  public void addChild(ClosureTableTreeBo closureTableTreeBo) {
    children.add(closureTableTreeBo);
  }

}
