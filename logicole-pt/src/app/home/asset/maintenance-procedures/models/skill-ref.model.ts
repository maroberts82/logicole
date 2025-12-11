// TODO code does not exist on the data object returned, Ref is not needed
import {OrganizationRef} from '@lc-app-models';

export class SkillRef {

  public id: string;
  public name: string;
  public code: string;
  public authoritativeCode: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: SkillRef) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.code = obj && obj.code;
    this.authoritativeCode = (obj && obj.authoritativeCode) ? obj.authoritativeCode : '';
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
  }
}
