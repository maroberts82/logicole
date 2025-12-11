import {MiscellaneousSupplyRef} from './miscellaneous-supply-ref.model';

export class MaintenanceProcedureMiscellaneousSupply {
  public miscellaneousSupplyId: string;
  public miscellaneousSupplyRef: MiscellaneousSupplyRef;
  public inspection: boolean;
  public preventativeMaintenance: boolean;
  public calibration: boolean;
  public scheduledPartsReplacement: boolean;
  public acceptance: boolean;

  public isMarkedForDelete: boolean;
  public isMarkedForEdit: boolean;

  constructor(obj?: MaintenanceProcedureMiscellaneousSupply) {
    this.miscellaneousSupplyId = obj && obj.miscellaneousSupplyId;
    this.miscellaneousSupplyRef = obj && obj.miscellaneousSupplyRef;
    this.inspection = obj && obj.inspection;
    this.preventativeMaintenance = obj && obj.preventativeMaintenance;
    this.calibration = obj && obj.calibration;
    this.scheduledPartsReplacement = obj && obj.scheduledPartsReplacement;
    this.acceptance = obj && obj.acceptance;
  }
}
