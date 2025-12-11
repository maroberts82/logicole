import {GenericPartRef} from '@lc-maintenance-procedure-models';

export class MaintenanceProcedureGenericPart {
  public genericPartId: string;
  public genericPartRef: GenericPartRef;
  public quantity: number;
  public maintenanceIntervalType: string;

  public isMarkedForDelete: boolean;
  public isMarkedForEdit: boolean;

  constructor(obj?: MaintenanceProcedureGenericPart) {
    this.genericPartId = obj && obj.genericPartId;
    this.genericPartRef = obj && obj.genericPartRef;
    this.quantity = obj && obj.quantity;
    this.maintenanceIntervalType = obj && obj.maintenanceIntervalType;
  }
}
