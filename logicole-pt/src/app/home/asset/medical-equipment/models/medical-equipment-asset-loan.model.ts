import {Note, OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentAssetLoanToInformation} from './medical-equipment-asset-loan-to-information.model';
import {MedicalEquipmentAssetLoanFromInformation} from './medical-equipment-asset-loan-from-information.model';

export class MedicalEquipmentAssetLoan {
  public isActive: boolean ;

  public id: string = '';
  public loanIdentifier: string;

  public loanFromInformation: MedicalEquipmentAssetLoanFromInformation;
  public loanToInformation: MedicalEquipmentAssetLoanToInformation;
  public managedByNodeRef: OrganizationRef;
  public notes: Note[] = [];
}
