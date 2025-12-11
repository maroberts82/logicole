import {of} from 'rxjs';
import {Seller} from '@lc-seller-models';
import {BuyerAccountType} from '../../../../../../order/models/buyer-account-type';
import {BuyerSellerAccountDTO} from '../../../../../../order/models/buyer-seller-account-dto.model';

export class BuyerAccountServiceMock {

  public states: Array<any> = [
  ];

  public currentBuyerSellerAccount: BuyerSellerAccountDTO = new BuyerSellerAccountDTO();


  public getSellerList() {
    const seller = new Seller();
    return of([seller]);
  }

  public verifyAccount(){
    return true;
  }

  public verifyAccountInformationForm() {
    return true;
  }

  public verifyAddressForm() {
    return true;
  }

  public verifyContactForm() {
    return true;
  }

  public showByAccountType(type: BuyerAccountType) {
    return true;
  }


  public saveCustomerAccount() {
  }

  public deleteCustomerAccount() {
  }

  public checkOkToSaveBuyerSellerAccount() {
    return null;
  }

  public loadAssociatedBuyerAccounts() {
    return new Promise<[BuyerSellerAccountDTO]>(resolve => resolve([new BuyerSellerAccountDTO()]));
  }

  public selectCustomer(item){
  }
}
