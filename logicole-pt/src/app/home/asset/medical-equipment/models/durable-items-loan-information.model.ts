import {OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentAssetLoanRef} from './medical-equipment-asset-loan-ref.model';

export class DurableItemsLoanInformation {
  public isRenewed: boolean ;

  public loanStartDate: Date;
  public reminderDate: Date;
  public loanEndDate: Date;

  public loanByFirstName: string = '';
  public loanByLastName: string = '';
}
