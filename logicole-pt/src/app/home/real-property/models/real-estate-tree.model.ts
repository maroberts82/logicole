import {LcTreeData} from '../../../models/lc-NodeTree.model';

export class RealEstateTree extends LcTreeData {
  public id: string;
  public name: string;
  public nodeType: string;
  public parentId: string;
  public childIds: Array<string>;

  constructor(obj?: RealEstateTree) {
    super();
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.nodeType = obj && obj.nodeType || '';
    this.parentId = obj && obj.parentId || '';
    this.childIds = obj && obj.childIds || [];
  }

  public toString(): string {
    return this.name;
  }

}
