import {OrganizationRef} from '@lc-app-models';

export class RegulatoryComplianceActionRef {
  public id: string;
  public name: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: RegulatoryComplianceActionRef) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
  }
}
