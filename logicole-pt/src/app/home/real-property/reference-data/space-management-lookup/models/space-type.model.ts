import {OrganizationRef} from '@lc-app-models';
import {SpaceCode} from '../../../space/models/space-code.model';

export class SpaceType {
  public id: string;
  public name: string;
  public managedByNodeRef: OrganizationRef;
  public subtypes: Array<SpaceCode>;
  public spaceCodeList: string;

  constructor(obj?: SpaceType) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
    this.subtypes = obj && obj.subtypes || [];
    this.spaceCodeList = obj && obj.spaceCodeList || null;
  }
}
