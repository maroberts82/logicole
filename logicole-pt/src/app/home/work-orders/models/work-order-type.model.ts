import {OrganizationRef} from '@lc-app-models';

export class WorkOrderType {
  public id: string;
  public name: string;
  public isActive: boolean;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.isActive = obj && obj.isActive;
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
  }
}
