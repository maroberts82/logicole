import {OrganizationRef} from '@lc-app-models';
import {MedicalEquipmentAssetLoanToInformation} from './medical-equipment-asset-loan-to-information.model';

export class MedicalEquipmentAssetLoanSearchResults {
  public isActive: boolean ;

  public id: string;
  public loanIdentifier: string;

  public loanToInformation: MedicalEquipmentAssetLoanToInformation;
  public loanToCustomerRef: OrganizationRef;
  public loanToOrganizationRef: OrganizationRef;
  public managedByNodeRef: OrganizationRef;
}
