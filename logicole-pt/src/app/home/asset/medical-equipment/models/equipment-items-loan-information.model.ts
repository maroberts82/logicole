import {OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentAssetLoanRef} from './medical-equipment-asset-loan-ref.model';

export class EquipmentItemsLoanInformation {
  public isRenewed: boolean;

  public lastInspectionDate: Date;
  public loanStartDate: Date;
  public reminderDate: Date;
  public loanEndDate: Date;

  public loanByFirstName: string = '';
  public loanByLastName: string = '';

  // PT Only:
  public isMarkedForDelete: boolean;
  public ecn: string = '';
}
