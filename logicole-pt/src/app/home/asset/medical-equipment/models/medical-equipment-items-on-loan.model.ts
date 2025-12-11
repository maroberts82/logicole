import {MedicalEquipmentAssetLoanRef} from './medical-equipment-asset-loan-ref.model';
import {AssetRef} from '../../asset-management/models/asset-ref.model';

export class MedicalEquipmentItemsOnLoan {
  public isRenewed: boolean;

  public id: string = '';
  public identifier: string = '';
  public loanByName: string = '';

  public lastInspectionDate: Date;
  public loanStartDate: Date;
  public reminderDate: Date;
  public loanEndDate: Date;

  public assetRef: AssetRef;
  public equipmentLoanRef: MedicalEquipmentAssetLoanRef;

  // PT Only:
  public isMarkedForDelete: boolean;
  public selected: boolean = false;
}
