import {OrganizationRef} from '@lc-app-models';

export class BuyerRef {
  public id: string;
  public name: string;
  public currentNodeRef: OrganizationRef;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: BuyerRef) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.currentNodeRef = obj && obj.currentNodeRef;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }
}
