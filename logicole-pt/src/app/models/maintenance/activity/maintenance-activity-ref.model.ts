import {OrganizationRef} from '@lc-app-models';
import {LaborRate} from './laborRate.model';

export class MaintenanceActivityRef {
  public id: string;
  public serviceId: string;
  public serviceName: string;
  public managedByNodeRef: OrganizationRef;
  public laborRate: LaborRate;

  constructor(obj?: MaintenanceActivityRef) {
    this.id = obj && obj.id;
    this.serviceId = obj && obj.serviceId;
    this.serviceName = obj && obj.serviceName;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.laborRate = obj && obj.laborRate;
  }

}
