import {Component, OnInit} from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {BuyerAccountService} from '../services/buyer-account.service';
import {Seller} from '@lc-seller-models';
import {BuyerSellerAccountDTO} from '../../../../../../order/models/buyer-seller-account-dto.model';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../../services/util.service';


@Component({
  selector: 'buyer-account-details',
  templateUrl: 'new-buyer-account.component.html',
})
export class NewBuyerAccountComponent implements OnInit {

  public loadingSellers: boolean = false;
  public sellers: Array<Seller> = [];

  public customerAccountInfoForm: NgForm;

  constructor(private stateNavigationService: StateNavigationService,
              public buyerAccountService: BuyerAccountService,
              private notificationService: NotificationService,
              public utilService: UtilService) { }

  public ngOnInit() {
    if (this.buyerAccountService.currentBuyerSellerAccount === null) {
      this.buyerAccountService.currentBuyerSellerAccount = new BuyerSellerAccountDTO();
    }
  }

  public createAccount(){
    if (this.customerAccountInfoForm && this.customerAccountInfoForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.customerAccountInfoForm));
      return;
    }
    this.buyerAccountService.saveCustomerAccount();
    this.stateNavigationService.navigateTo(RouteConstants.ORGANIZATION_SERVICES_CUSTOMER_SELECT_NEW_SUPPLIER);
  }

  public goBack(): void {
    this.buyerAccountService.selectCustomer(this.buyerAccountService.associatedBuyerSellerAccounts[0]);
    this.stateNavigationService.navigateTo(RouteConstants.ORGANIZATION_SERVICES_CUSTOMER_SELECT_NEW_SUPPLIER);
  }

}
