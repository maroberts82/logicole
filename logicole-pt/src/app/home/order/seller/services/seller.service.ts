import {Injectable} from '@angular/core';
import {BehaviorSubject, Observable} from 'rxjs';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SellerApiService} from './seller-api.service';
import {Seller} from '@lc-seller-models';
import {BuyerSellerAccountDTO} from '../../models/buyer-seller-account-dto.model';
import {tap} from 'rxjs/operators';
import {SellerLocation} from '../../../fulfillment/models/seller-location.model';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';
import {OrderElementConstants} from '../../constants/element.constants';
import {SellerCallNumber} from '../../../fulfillment/models/seller-call-number.model';
import {BuyerSellerAccount} from '../../models/BuyerSellerAccount';
import { UserSellerAccount } from 'app/home/fulfillment/models/user-seller-account.model';
import {OrganizationSellerAccountNumber} from '../../models/OrganizationSellerAccountNumber';

@Injectable({
  providedIn: 'root'
})
export class SellerService {

  public selectedSellerId: string;
  public currentSeller: Seller = new Seller();
  public nonContractedSeller: Seller = new Seller();
  public sellerTypes: Array<any> = [
    'Internal',
    'External',
    'Reachback',
    'DCAM'
  ];
  public internalSellerList: Seller[] = [];
  public isAccountInfoFormEnabled = false;
  public isAccountLocationFormEnabled = false;
  public isThereAPrimaryAddress: boolean = false;
  public isAccountUserFormCompleted: boolean = false;
  public associatedBuyerSellerAccounts: Array<BuyerSellerAccountDTO> = [];
  public autoFulfillmentIndicators: Array<boolean> = [];
  public autoFulfillmentStateChanged: Array<boolean> = [];
  public isAssociatedBuyerAccountsLoading: boolean = false;
  public isAccountAuthorizedSupplierFormEnabled: boolean = true;
  public isRoutingBackFromSellerDetail: boolean = false;
  public sellerAdd$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public sellerData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public fieldOperatingAgencies: Array<any> = [
    'Field Operating Agency 1',
    'Field Operating Agency 2'
  ];

  public drugEnforcementOptions: Array<any> = [
    '123456NQ Start: 2017 Jan 01 End: 2019 Dec 31',
    '453456PX Start: 2016 Jan 31 End: 2019 Oct 15'
  ];
  public drugEnforcementData: String;

  public acceptedDocumentTypes: Array<any> = [
    'Document Type 1',
    'Document Type 2'
  ];
  public acceptedDocumentType: String;

  public maxOrderLimit: number = 25000;
  public isMaxOrderLimitValid: boolean = true;

  public myTestString: string = 'Tom';

  public confirmingDelete: boolean = false;
  public isDeleted: boolean = false;
  public canCreateSeller: boolean = false;
  public canEditInfoSection: boolean = false;
  public canEditLocationSection: boolean = false;
  public canEditAssiciatedBuyerAccounts: boolean = false;
  public newSeller: boolean;
  public locationForm: NgForm;


  constructor(private logger: LoggerService,
              private sellerApiService: SellerApiService,
              private notificationService: NotificationService,
              private loginService: LoginService,
              private utilService: UtilService,
              private stateNavigationService: StateNavigationService,
              private permissionService: PermissionService) {
    this.canCreateSeller = this.permissionService.checkElements(OrderElementConstants.ORDER_SELLER_CREATE);
    this.canEditInfoSection = this.permissionService.checkElements(OrderElementConstants.ORDER_SELLER_MODIFY);
    this.canEditLocationSection = this.permissionService.checkElements(OrderElementConstants.ORDER_SELLER_MODIFY);
    this.canEditAssiciatedBuyerAccounts = this.permissionService.checkElements(OrderElementConstants.ORDER_SELLER_MODIFY);
  }

  public createSeller() {
    this.currentSeller = new Seller();
    this.confirmingDelete = false;
    this.isDeleted = false;
    this.isAccountInfoFormEnabled = true;
    this.isAccountLocationFormEnabled = true;
    this.newSeller = true;
    this.currentSeller.isActive = true;
    this.currentSeller.isExternal = true;
  }

  public resetStates() {
    this.confirmingDelete = false;
    this.isDeleted = false;
    this.isAccountInfoFormEnabled = false;
    this.isAccountLocationFormEnabled = false;
    this.isAccountAuthorizedSupplierFormEnabled = false;
    this.newSeller = false;
  }

  public getInternalSellerList() {
    return this.sellerApiService.getInternalSellerList().toPromise().then((result) => {
        this.internalSellerList = result;
        if (this.selectedSellerId === null || this.selectedSellerId === undefined) {
          this.selectedSellerId = this.internalSellerList[0].id;
        }
        return true;
      },
      error => {
        this.notificationService.errorMsg('Error loading Suppliers');
        return false;
      }
    );
  }

  public getPrimeVendorListByBuyerOrganizationId(orgId: string) {
    return this.sellerApiService.getPrimeVendorListByBuyerOrganizationId(orgId).toPromise().then((result) => {
        return result;
      },
      error => {
        this.notificationService.errorMsg('Error loading Prime Vendor List');
      }
    );
  }

  public getSellerTypeOrderConfiguration(type: string) {
    return this.sellerApiService.getSellerTypeOrderConfiguration(type);
  }

  public getAllSellers() {
    return this.sellerApiService.getAllSellers();
  }

  public getSellerList(sellerIndicator: boolean) {
    return this.sellerApiService.getSellerList(sellerIndicator);
  }

  public getSellerLocationsBySellerId(sellerId: string) {
    return this.sellerApiService.getSellerLocationsBySellerId(sellerId);
  }

  public getSellerAccountsByUserProfileId(userProfileId: string): Observable<Array<Seller>> {
    this.logger.info('load Seller Accounts by User Profile ID');
    return this.sellerApiService.getSellerAccountsByUserProfileId(userProfileId);
  }

  public getSellerAccount(accountId: string): Observable<Seller> {
    return this.sellerApiService.getSellerAccount(accountId);
  }

  private verifyPrimaryAddressWasSet(location: SellerLocation) {
    this.isThereAPrimaryAddress = false;
    Object.values(location.address).forEach((address) => {
      if (address.isPrimary) {
        this.isThereAPrimaryAddress = true;
        return;
      }
    });
  }

  // public convertState(abbrev: string) {
  //   for (let i = 0; i < this.states.length; i++) {
  //     if (this.states[i].value === abbrev) {
  //       return this.states[i].text;
  //     }
  //   }
  //   return '';
  // }

  public sellerUserFormIsValid() {
    let isValid: boolean = false;
    if (!this.verifyUserForm()) {
      this.notificationService.warningMsg('Further User information required');
    } else {
      isValid = true;
    }
    return isValid;
  }

  public verifyUserForm() {
    const complete = true;
    this.isAccountUserFormCompleted = complete;
    return complete;
  }

  public deleteSellerLocation(locationId: string) {
    return this.sellerApiService.deleteSellerLocation(locationId).pipe(
      tap(() => this.sellerData$.next(true))
    );
  }

  public saveNewSeller(sellerToSave: Seller) {
    return this.sellerApiService.saveNewSeller(sellerToSave).pipe(
      tap(() => this.sellerData$.next(true))
    );
  }

  public save(sellerToSave: Seller) {
    return this.sellerApiService.save(sellerToSave).pipe(
      tap(() => this.sellerData$.next(true))
    );
  }

  public saveLocation(location: SellerLocation) {
    return this.sellerApiService.saveLocation(location).pipe(
      tap((result) => {
        this.currentSeller.locations = result;
        if (this.stateNavigationService.isCurrentState(RouteConstants.ORDER_CATALOG_NEW_SUPPLIER.name)) {
          this.sellerAdd$.next(true);
          this.stateNavigationService.navigateTo(RouteConstants.ORDER_CATALOG_NON_CATALOG_PURCHASE);
        }
      })
    );
  }

  public getSellerById(id: string): Observable<Seller> {
    return this.sellerApiService.getSellerById(id);
  }

  public getSellerListByType(type: string): Observable<Seller[]> {
    return this.sellerApiService.getSellerListByType(type);
  }

  public getSellerListByTypes(types: string[]): Observable<Seller[]> {
    return this.sellerApiService.getSellerListByTypes(types);
  }

  public getBuyerSellerAccountListBySellerId() {
    return this.sellerApiService.getBuyerSellerAccountListBySellerId(this.currentSeller.id);
  }

  public loadBuyerAccounts(buyerSellerAccountDTOs: Array<BuyerSellerAccountDTO>) {
    this.associatedBuyerSellerAccounts = [];
    this.associatedBuyerSellerAccounts = buyerSellerAccountDTOs;
    if (!buyerSellerAccountDTOs) {
      return;
    }
    this.autoFulfillmentIndicators = [];
    this.autoFulfillmentStateChanged = [];
    for (const account of this.associatedBuyerSellerAccounts) {
      this.autoFulfillmentIndicators.push(account.autoFulfillmentIndicator);
      this.autoFulfillmentStateChanged.push(false);
    }
  }

  public saveBuyerAccountsAutoFulfillment(index) {
    this.associatedBuyerSellerAccounts[index].autoFulfillmentIndicator = this.autoFulfillmentIndicators[index];
    this.sellerApiService.saveBuyerSellerAccount(this.associatedBuyerSellerAccounts[index]).subscribe((result) => {
        const returnedBuyerAccount: BuyerSellerAccountDTO = result;
        for (let i = 0; i < this.associatedBuyerSellerAccounts.length; i++) {
          if (this.associatedBuyerSellerAccounts[i].id === returnedBuyerAccount.id) {
            this.associatedBuyerSellerAccounts[i] = returnedBuyerAccount;
            break;
          }
        }
        this.notificationService.successMsg('Auto-fulfillment for customer ' + returnedBuyerAccount.organizationId + ' updated', 'Item Updated', {positionClass: 'toast-top-center'});
      },
      error => {
        this.isAssociatedBuyerAccountsLoading = false;
        this.notificationService.errorMsg('Error saving the Auto-fulfillment state for the customer');
        this.logger.error(`Error saving the Auto-fulfillment state for the customer: ${error}`);
      });
  }

  public resetBuyerAccountAutoFulfillmentState() {
    for (let j = 0; j < this.associatedBuyerSellerAccounts.length; j++) {
      this.autoFulfillmentIndicators[j] = this.associatedBuyerSellerAccounts[j].autoFulfillmentIndicator;
    }
  }

  public getSellerTypes() {
    return this.sellerApiService.getSellerTypes();
  }

  public getSellerForOrganizationIdentifier(organizationId?: string): Observable<Seller> {
    if (organizationId) {
      return this.sellerApiService.getSellerForOrganizationIdentifier(organizationId);
    } else {
      return this.sellerApiService.getSellerForOrganizationIdentifier(this.loginService.getCurrentUser().profile.currentNodeRef.id);
    }
  }

  public getCallNumber(sellerId: string): Observable<SellerCallNumber>{
    return this.sellerApiService.getCallNumber(sellerId);
  }

  public getBuyerSellerAccountBySellerAndBuyerId(buyerId:string, sellerId: string): Observable<BuyerSellerAccount>{
    return this.sellerApiService.getBuyerSellerAccountBySellerAndBuyerId(buyerId, sellerId);
  }

  public saveBuyerSellerAccount(buyerSellerAccountDTO: BuyerSellerAccountDTO): Observable<BuyerSellerAccountDTO>{
    return this.sellerApiService.saveBuyerSellerAccount(buyerSellerAccountDTO);
  }

   public getUserSellerAccountNumber(sellerId: string): Observable<UserSellerAccount>{
     return this.sellerApiService.getUserSellerAccountNumber(sellerId);
  }

  public saveUserSellerAccount(userSellerAccount: UserSellerAccount): Observable<UserSellerAccount>{
    return this.sellerApiService.saveUserSellerAccount(userSellerAccount);
  }

  public getOrganizationSellerAccountNumber(sellerId: string): Observable<OrganizationSellerAccountNumber>{
    return this.sellerApiService.getOrganizationSellerAccountNumber(sellerId);
  }

  public saveOrganizationSellerAccountNumber(organizationSellerAccountNumber: OrganizationSellerAccountNumber): Observable<OrganizationSellerAccountNumber>{
    return this.sellerApiService.saveOrganizationSellerAccountNumber(organizationSellerAccountNumber);
  }

}
