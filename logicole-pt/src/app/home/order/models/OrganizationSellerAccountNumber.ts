import {OrganizationRef} from '@lc-app-models';
import {SellerRef} from '../../fulfillment/models/seller-ref.model';

export class OrganizationSellerAccountNumber {
  public organizationRef: OrganizationRef;
  public sellerRef: SellerRef;
  public accountNumber: string;
  public contractNumber: string;
  public contractStartDate: Date;
  public contractEndDate: Date;


  constructor(obj?: OrganizationSellerAccountNumber){
    this.organizationRef = obj && obj.organizationRef || null;
    this.sellerRef = obj && obj.sellerRef || null;
    this.accountNumber = obj && obj.accountNumber || '';
    this.contractNumber = obj && obj.contractNumber || null;
    this.contractStartDate = obj && obj.contractStartDate|| null;
    this.contractEndDate = obj && obj.contractEndDate || null;
  }
}
