import {OrganizationRef} from '@lc-app-models';

export class ProjectType {
  public id: string;
  public type: string;
  public isRpir: boolean;
  public managedByNodeRef: OrganizationRef;
  public hashValue: number;

  constructor(obj?: any) {
    this.id = obj?.id || null;
    this.type = obj?.type || null;
    this.isRpir = obj?.isRpir || null;
    this.managedByNodeRef = (obj?.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
    this.hashValue = obj?.hashValue || 0;
  }
}
