import {InvReturnPrimeVendorRef} from './inv-return-prime-vendor-ref.model';

export class InvReturnPrimeVendorCreditInfo {
  public primeVendorRef?: InvReturnPrimeVendorRef;
  public creditAccount?: string;
  public creditAmount?: number;
  public comments?: string;

  constructor(obj?: InvReturnPrimeVendorCreditInfo) {
    if (obj && obj.primeVendorRef) {
      this.primeVendorRef = new InvReturnPrimeVendorRef(obj.primeVendorRef);
    } else {
      this.primeVendorRef = new InvReturnPrimeVendorRef();
    }
    this.creditAccount = obj && obj.creditAccount || '';
    this.creditAmount = obj && obj.creditAmount || 0;
    this.comments = obj && obj.comments || '';
  }
}
