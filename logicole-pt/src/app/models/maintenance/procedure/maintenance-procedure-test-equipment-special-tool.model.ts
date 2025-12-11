import {TestEquipmentSpecialToolRef} from './test-equipment-special-tool-ref.model';

export class MaintenanceProcedureTestEquipmentSpecialTool {
  public testEquipmentSpecialToolId: string;
  public testEquipmentSpecialToolRef: TestEquipmentSpecialToolRef;
  public inspection: boolean;
  public preventativeMaintenance: boolean;
  public calibration: boolean;
  public scheduledPartsReplacement: boolean;
  public acceptance: boolean;

  public isMarkedForDelete: boolean;
  public isMarkedForEdit: boolean;

  constructor(obj?: MaintenanceProcedureTestEquipmentSpecialTool) {
    this.testEquipmentSpecialToolId = obj && obj.testEquipmentSpecialToolId;
    this.testEquipmentSpecialToolRef = obj && obj.testEquipmentSpecialToolRef;
    this.inspection = obj && obj.inspection;
    this.preventativeMaintenance = obj && obj.preventativeMaintenance;
    this.calibration = obj && obj.calibration;
    this.scheduledPartsReplacement = obj && obj.scheduledPartsReplacement;
    this.acceptance = obj && obj.acceptance;
  }
}
