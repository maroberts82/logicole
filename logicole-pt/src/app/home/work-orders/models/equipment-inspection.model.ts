import {EquipmentInspectionStatusEnum} from './equipment-inspection-status.enum';

export class EquipmentInspection {
  public equipmentId: string;
  public equipmentInspectionStatus: string;
  public comment: string;
  public statusDate: Date;

  // PT Only
  public equipmentIdentifier: string;
  public originalEquipmentInspectionStatus: string;
  public manuallyClicked: boolean;
  public originalComment: string;
  public manuallyEntered: boolean;

  constructor(obj?: EquipmentInspection) {
    this.equipmentId = obj && obj.equipmentId;
    this.equipmentIdentifier = obj && obj.equipmentIdentifier || '';
    this.equipmentInspectionStatus = obj && obj.equipmentInspectionStatus || EquipmentInspectionStatusEnum.UNDETERMINED;
    this.comment = obj && obj.comment || '';
    this.statusDate = obj && obj.statusDate || null;
  }

}
