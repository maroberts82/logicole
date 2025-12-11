import {Injectable} from '@angular/core';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {BuyerAccountType} from '../../../../../../order/models/buyer-account-type';
import {BuyerService} from '../../../services/buyer.service';
import {BuyerApiService} from '../../../services/buyer-api.service';
import {Seller, SellerUserAccount} from '@lc-seller-models';
import {SellerApiService} from '../../../../../../order/seller/services/seller-api.service';
import {BuyerSellerAccountDTO} from '../../../../../../order/models/buyer-seller-account-dto.model';
import {BuyerSellerAccountSaveAttemptResponse} from '../../../../../../order/models/buyer-seller-account-save-attempt-response';
import {ArraySortPipePipe} from '../../../../../../../pipes/array-sort-pipe.pipe';
import {map} from 'rxjs/operators';
import {BuyerAccountConfigurationComponent} from '../buyer-account-configuration/buyer-account-configuration.component';

@Injectable()
export class BuyerAccountService {

    public currentBuyerSellerAccount: BuyerSellerAccountDTO = new BuyerSellerAccountDTO();
    public currentNonContractedAccountNumber: string = '';
    public currentBuyerAccountType: BuyerAccountType;
    public loadingCustomerAccount: boolean = false;
    public sellers: Array<Seller> = [];
    public isMinOrderValueValidisMinOrderValueValid: boolean = true;
    public isMaxOrderValueValid: boolean = true;
    public associatedBuyerSellerAccounts: Array<BuyerSellerAccountDTO> = [];
    public isAssociatedBuyerAccountsLoading: boolean = false;
    // public currentMinorityOwnedIndicator: boolean;
    // public currentSmallBusinessIndicator: boolean;
    // public currentWomanOwnedIndicator: boolean;
    // public currentLocalContractIndicator: boolean;
    // public currentPurchaseCardIndicator: boolean;
    // public currentAutoReceiptsIndicator: boolean;
    public states: Array<any> = [
        {text: 'Alabama', value: 'Alabama'},
        {text: 'Alaska', value: 'Alaska'},
        {text: 'American Samoa', value: 'American Samoa'},
        {text: 'Arizona', value: 'Arizona'},
        {text: 'Arkansas', value: 'Arkansas'},
        {text: 'California', value: 'California'},
        {text: 'Colorado', value: 'Colorado'},
        {text: 'Connecticut', value: 'Connecticut'},
        {text: 'Delaware', value: 'Delaware'},
        {text: 'District of Columbia', value: 'District of Columbia'},
        {text: 'Florida', value: 'Florida'},
        {text: 'Georgia', value: 'Georgia'},
        {text: 'Guam', value: 'Guam'},
        {text: 'Hawaii', value: 'Hawaii'},
        {text: 'Idaho', value: 'Idaho'},
        {text: 'Illinois', value: 'Illinois'},
        {text: 'Indiana', value: 'Indiana'},
        {text: 'Iowa', value: 'Iowa'},
        {text: 'Kansas', value: 'Kansas'},
        {text: 'Kentucky', value: 'Kentucky'},
        {text: 'Louisiana', value: 'Louisiana'},
        {text: 'Maine', value: 'Maine'},
        {text: 'Maryland', value: 'Maryland'},
        {text: 'Massachusetts', value: 'Massachusetts'},
        {text: 'Michigan', value: 'Michigan'},
        {text: 'Minnesota', value: 'Minnesota'},
        {text: 'Mississippi', value: 'Mississippi'},
        {text: 'Missouri', value: 'Missouri'},
        {text: 'Montana', value: 'Montana'},
        {text: 'Nebraska', value: 'Nebraska'},
        {text: 'Nevada', value: 'Nevada'},
        {text: 'New Hampshire', value: 'New Hampshire'},
        {text: 'New Jersey', value: 'New Jersey'},
        {text: 'New Mexico', value: 'New Mexico'},
        {text: 'New York', value: 'New York'},
        {text: 'North Carolina', value: 'North Carolina'},
        {text: 'North Marianas Islands', value: 'North Marianas Islands'},
        {text: 'North Dakota', value: 'North Dakota'},
        {text: 'Ohio', value: 'Ohio'},
        {text: 'Oklahoma', value: 'Oklahoma'},
        {text: 'Oregon', value: 'Oregon'},
        {text: 'Pennsylvania', value: 'Pennsylvania'},
        {text: 'Puerto Rico', value: 'Puerto Rico'},
        {text: 'Rhode Island', value: 'Rhode Island'},
        {text: 'South Carolina', value: 'South Carolina'},
        {text: 'South Dakota', value: 'South Dakota'},
        {text: 'Tennessee', value: 'Tennessee'},
        {text: 'Texas', value: 'Texas'},
        {text: 'Utah', value: 'Utah'},
        {text: 'Vermont', value: 'Vermont'},
        {text: 'Virginia', value: 'Virginia'},
        {text: 'Virgin Islands', value: 'Virgin Islands'},
        {text: 'Washington', value: 'Washington'},
        {text: 'West Virginia', value: 'West Virginia'},
        {text: 'Wisconsin', value: 'Wisconsin'},
        {text: 'Wyoming', value: 'Wyoming'}
    ];
  public message: string;
  public sellerName: string;

    constructor(private logger: LoggerService, private notificationService: NotificationService, private sellerApiService: SellerApiService, private buyerApiService: BuyerApiService,
                private arraySortPipe: ArraySortPipePipe,
                public buyerService: BuyerService, private loginService: LoginService) { }

    // public verifyAccount(){
    //   return this.verifyAccountInformationForm() && this.verifyAddressForm() && this.verifyContactForm();
    // }

    // public verifyAccountInformationForm() {
    //     let complete = true;
    //     // const estLeadDays = +this.currentBuyerAccount.buyerAccount.estimatedLeadDays;
    //     // const ackHours = +this.currentBuyerAccount.buyerAccount.acknowledgementHours;
    //     if (!this.isMinOrderValueValid || !this.isMaxOrderValueValid ) {
    //         complete = false;
    //     } else if (this.showByAccountType(BuyerAccountType.NON_CONTRACTED) &&
    //             (this.currentBuyerSellerAccount.customerAccountNumber === undefined ||
    //             this.currentBuyerSellerAccount.customerAccountNumber === null ||
    //             this.currentBuyerSellerAccount.customerAccountNumber === '')) {
    //         complete = false;
    //     // } else if (this.showByAccountType(BuyerAccountType.CONTRACTED) &&
    //     //         (this.currentBuyerAccount.buyerAccount.estimatedLeadDays === null || isNaN(estLeadDays) || this.currentBuyerAccount.buyerAccount.estimatedLeadDays === undefined ||
    //     //          this.currentBuyerAccount.buyerAccount.acknowledgementHours === null || isNaN(ackHours) || this.currentBuyerAccount.buyerAccount.acknowledgementHours === undefined)) {
    //     //     complete = false;
    //     }
    //     return complete;
    // }

    // public verifyAddressForm() {
    //     let complete: boolean = true;
    //     if (this.currentBuyerSellerAccount.address) {
    //         for (let i = 0; i < this.currentBuyerSellerAccount.address.length; i++) {
    //             if (this.currentBuyerSellerAccount.address[i].line1 === undefined || this.currentBuyerSellerAccount.address[i].city === undefined ||
    //                 this.currentBuyerSellerAccount.address[i].state === undefined || this.currentBuyerSellerAccount.address[i].zip === undefined ||
    //                 this.currentBuyerSellerAccount.address[i].country === undefined ||
    //                 this.currentBuyerSellerAccount.address[i].line1 === null || this.currentBuyerSellerAccount.address[i].city === null ||
    //                 this.currentBuyerSellerAccount.address[i].state === null || this.currentBuyerSellerAccount.address[i].zip === null ||
    //                 this.currentBuyerSellerAccount.address[i].country === null ||
    //                 this.currentBuyerSellerAccount.address[i].line1 === '' || this.currentBuyerSellerAccount.address[i].city === '' ||
    //                 this.currentBuyerSellerAccount.address[i].state === '' || this.currentBuyerSellerAccount.address[i].zip === '' ||
    //                 this.currentBuyerSellerAccount.address[i].country === '') {
    //                 complete = false;
    //                 break;
    //             }
    //         }
    //     }
    //     return complete;
    // }

    // public verifyContactForm() {
    //     let complete = true;
    //     if (this.currentBuyerSellerAccount.contact) {
    //         for (let i = 0; i < this.currentBuyerSellerAccount.contact.length; i++) {
    //             if (this.currentBuyerSellerAccount.contact[i].firstName === undefined || this.currentBuyerSellerAccount.contact[i].lastName === undefined ||
    //                 this.currentBuyerSellerAccount.contact[i].firstName === null || this.currentBuyerSellerAccount.contact[i].lastName === null ||
    //                 this.currentBuyerSellerAccount.contact[i].firstName === '' || this.currentBuyerSellerAccount.contact[i].lastName === '') {
    //                 complete = false;
    //                 break;
    //             }
    //         }
    //     }
    //     return complete;
    // }

    public showByAccountType(type: BuyerAccountType) {
        let okToShow: boolean = false;
        if (type === null || this.currentBuyerSellerAccount === null || this.currentBuyerSellerAccount === undefined || this.currentBuyerSellerAccount.sellerTypeDescription === null) {
            okToShow = false;
        } else {
            const typeUpper = this.currentBuyerSellerAccount.sellerTypeDescription.toUpperCase();
            if (typeUpper.indexOf('NON-CONTRACTED') > -1 && type === BuyerAccountType.NON_CONTRACTED) {
                okToShow = true;
            } else if (typeUpper.indexOf('PRIME') > -1 && type === BuyerAccountType.PRIME_VENDOR) {
                okToShow = true;
            } else if ((typeUpper.indexOf('DLA') > -1 || typeUpper.indexOf('GSA') > -1) && type === BuyerAccountType.DLA_OR_GSA) {
                okToShow = true;
            } else if ((typeUpper.indexOf('CAIM') > -1 || typeUpper.indexOf('INTERNAL') > -1) && type === BuyerAccountType.CAIM_SOS_OR_INTERNAL_LOG) {
                okToShow = true;
            } else if (typeUpper.indexOf('CONTRACTING') > -1 && type === BuyerAccountType.CONTRACTED) {
                okToShow = true;
            } else {
                okToShow = false;
            }
        }
        return okToShow;
    }

    public setNonContractedAccountNumber() {
        // if (this.currentBuyerSellerAccount !== null && this.showByAccountType(BuyerAccountType.NON_CONTRACTED)) {
        //     for (let i = 0; i < this.currentBuyerAccount.buyerAccount.userAccount.length; i++) {
        //         if (this.currentBuyerAccount.buyerAccount.userAccount[i].userId === this.loginService.currentUser.profile.id) {
        //             this.currentNonContractedAccountNumber = this.currentBuyerAccount.buyerAccount.userAccount[i].accountNumber;
        //             break;
        //         }
        //     }
        // }
    }
    public saveNonContractedAccountNumber() {
        // if (this.currentBuyerAccount !== null && this.showByAccountType(BuyerAccountType.NON_CONTRACTED)) {
        //     let found: boolean = false;
        //     for (let i = 0; i < this.currentBuyerAccount.buyerAccount.userAccount.length; i++) {
        //         if (this.currentBuyerAccount.buyerAccount.userAccount[i].userId === this.loginService.currentUser.profile.id) {
        //             this.currentBuyerAccount.buyerAccount.userAccount[i].accountNumber = this.currentNonContractedAccountNumber;
        //             found = true;
        //             break;
        //         }
        //     }
        //     if (!found) {
        //         const newUserAccount: SellerUserAccount = new SellerUserAccount();
        //         newUserAccount.userId = this.loginService.currentUser.profile.id;
        //         newUserAccount.accountNumber = this.currentNonContractedAccountNumber;
        //         if (this.currentBuyerAccount.buyerAccount.userAccount === null || this.currentBuyerAccount.buyerAccount.userAccount === undefined) {
        //             this.currentBuyerAccount.buyerAccount.userAccount = [];
        //         }
        //         this.currentBuyerAccount.buyerAccount.userAccount.push(newUserAccount);
        //     }
        // }
    }

    public saveCustomerAccount() {
      this.buyerApiService.saveBuyerAccount(this.currentBuyerSellerAccount).subscribe((sBuyer) => {
        this.currentBuyerSellerAccount = new BuyerSellerAccountDTO(sBuyer);
        this.loadAssociatedBuyerAccounts().subscribe();
      });
    }

    public deleteCustomerAccount() {
        return this.buyerApiService.deleteBuyerAccount(this.currentBuyerSellerAccount)
          .pipe(map(result => {
            this.associatedBuyerSellerAccounts = result;
            return result;
          }));
    }

    public checkOkToSaveBuyerSellerAccount() {
        return this.buyerApiService.checkOkToSaveBuyerSellerAccount(this.currentBuyerSellerAccount);
    }

    public loadAssociatedBuyerAccounts() {
        this.isAssociatedBuyerAccountsLoading = true;
        this.associatedBuyerSellerAccounts = [];
        return this.buyerApiService.getBuyerSellerAccountListForOrganization(this.buyerService.currentBuyer.organizationRef.id)
          .pipe(
            map(result => {
              this.isAssociatedBuyerAccountsLoading = false;
              this.associatedBuyerSellerAccounts = result;
              this.associatedBuyerSellerAccounts = this.arraySortPipe.transform(this.associatedBuyerSellerAccounts, 'sellerName');
              this.buyerService.refreshAuthorizedSuppliersDataRequired$.next(true);
              return this.associatedBuyerSellerAccounts;
            }));
    }

    public selectCustomer(item){
        this.currentBuyerSellerAccount = item;
        this.setNonContractedAccountNumber();
    }
}
