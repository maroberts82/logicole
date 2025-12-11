import {OrganizationRef} from '@lc-app-models';

export class MedicalEquipmentAssetLoanToInformation {
  public isActive: boolean ;

  public contractEndDate: Date;

  public address1: string = '';
  public address2: string = '';
  public city: string = '';
  public contractNumber: string = '';
  public contractType: string;
  public contractorCAGE: string = '';
  public contractorDodaac: string = '';
  public contractorDuns: string = '';
  public contractorName: string = '';
  public externalOrganizationName: string = '';
  public firstName: string = '';
  public individualStatus: string;
  public lastName: string = '';
  public loanToType: string = '';
  public poc: string = '';
  public service: string;
  public sponsorName: string = '';
  public sponsorPhone: string = '';
  public state: string = '';
  public unit: string = '';
  public workPhone: string = '';
  public zip: string = '';

  public loanToCustomerRef: OrganizationRef;
  public loanToOrganizationRef: OrganizationRef;
  public managedByNodeRef: OrganizationRef;
}
