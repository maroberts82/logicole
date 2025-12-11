import { Component, OnInit } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {SellerService} from '../services/seller.service';
import {NotificationService} from '@lc-services/*';

@Component({
    selector: 'seller-associated-buyer-account',
    templateUrl: 'seller-associated-buyer-account.component.html'
})
export class SellerAssociatedBuyerAccountComponent implements OnInit {

    public collapsed: boolean = false;

    constructor(private logger: LoggerService, public sellerService: SellerService,
                private notificationService: NotificationService) { }

    public ngOnInit() {
    }

    public manageBuyerAccounts() {
        if (this.sellerService.isAccountInfoFormEnabled || this.sellerService.isAccountLocationFormEnabled) {
            this.notificationService.warningMsg('Another section is being edited.  Only one section may be edited at a time');
        } else {
            this.sellerService.isAccountAuthorizedSupplierFormEnabled = true;
            for (let i = 0; i < this.sellerService.autoFulfillmentStateChanged.length; i++) {
                this.sellerService.autoFulfillmentStateChanged[i] = false;
            }
        }
    }

    public saveAutoFulfillmentState(index) {
        this.sellerService.saveBuyerAccountsAutoFulfillment(index);
        this.sellerService.isAccountAuthorizedSupplierFormEnabled = false;
    }

    public cancelAutoFulfillmentEdit() {
        this.sellerService.resetBuyerAccountAutoFulfillmentState();
        this.sellerService.isAccountAuthorizedSupplierFormEnabled = false;
    }
}
