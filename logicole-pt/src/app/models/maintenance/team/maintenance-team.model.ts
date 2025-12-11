import {OrganizationRef} from '@lc-app-models';

export class MaintenanceTeam {
  public id: string;
  public name: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: MaintenanceTeam) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }
}
