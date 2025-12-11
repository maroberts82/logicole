import {TreeModel} from '@circlon/angular-tree-component';

export class TreeEvent {
  public treeModel: TreeModel;
  public activateNodeId: number;

  constructor(treeModel: TreeModel, activateNodeId: number) {
    this.treeModel = treeModel;
    this.activateNodeId = activateNodeId;
  }

}
