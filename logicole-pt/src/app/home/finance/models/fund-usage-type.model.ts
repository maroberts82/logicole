import {OrganizationRef} from '@lc-app-models';

export class FundUsageType {
  public id: string;
  public name: string;
  public isSelectable: boolean;
  public managedByNodeRef: OrganizationRef;

  // PT Only
  public isSelected: boolean = false;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.isSelectable = obj && obj.isSelectable;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.isSelected = obj && obj.isSelected;
  }
}
