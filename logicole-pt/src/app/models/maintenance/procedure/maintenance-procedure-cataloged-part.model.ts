import {CatalogedPart} from '@lc-maintenance-procedure-models';

export class MaintenanceProcedureCatalogedPart {
  public catalogedPartId: string;
  public catalogedPart: CatalogedPart;
  public quantity: number;
  public maintenanceIntervalType: string;

  public isMarkedForDelete: boolean;
  public isMarkedForEdit: boolean;

  constructor(obj?: MaintenanceProcedureCatalogedPart) {
    this.catalogedPartId = obj && obj.catalogedPartId;
    this.catalogedPart = obj && obj.catalogedPart;
    this.quantity = obj && obj.quantity;
    this.maintenanceIntervalType = obj && obj.maintenanceIntervalType;
  }
}
