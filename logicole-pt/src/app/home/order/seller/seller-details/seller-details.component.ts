import {AfterViewChecked, ChangeDetectorRef, Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SellerService} from '../services/seller.service';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Seller} from '@lc-seller-models';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {ArraySortPipePipe} from '../../../../pipes/array-sort-pipe.pipe';
import {SellerType} from '../../../fulfillment/models/seller-type.model';
import {SellerLocation} from '../../../fulfillment/models/seller-location.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {SellerTypeRef} from '../../../fulfillment/models/seller-type-ref.model';
import {SellerTypeOrderConfiguration} from '../../../fulfillment/models/seller-type-order-configuration.model';
import {CurrentUserProfile, Organization} from '@lc-app-models';
import {OrganizationService} from '../../../organization/services/organization.service';
import {RouteConstants} from '@lc-constants/*';
import {OrganizationSellerAccountNumber} from '../../models/OrganizationSellerAccountNumber';
import {SellerRef} from '../../../fulfillment/models/seller-ref.model';
import { UserSellerAccount } from 'app/home/fulfillment/models/user-seller-account.model';

@Component({
  selector: 'lc-seller-details',
  templateUrl: 'seller-details.component.html'
})
export class SellerDetailsComponent implements OnInit, OnDestroy, AfterViewChecked {

  @Input() public showFooterButtons: boolean = true;
  public isDeletingSellerLocation: boolean = false;
  public isLoadingSellerLocations: boolean = false;
  public isLoadingSellerTypes: boolean = false;
  public isSavingSeller: boolean = false;
  public isNameChangeAllowed: boolean = false;
  public sellerCopy: Seller = new Seller();
  public sellerTypes: SellerType[] = [];
  public collapsed: boolean = false;
  public newLocation: boolean = false;
  public submissionFormTypeRequired: boolean = false;
  public locations: SellerLocation[] = [];
  public freeOnBoardOptions: string[] = ['', 'Destination', 'Origin', 'Other'];
  public doDAACOptions: string[] = ['', '365115 VA - FHCC', 'FA2020 HILL', 'FA2030 TINKER', 'FA2500 PETERSON', 'FA2521 PATRICK', 'FA2543 BUCKLEY'];
  public locationToEdit: SellerLocation;
  public locationsCopy: SellerLocation[] = [];
  public startingCallNumber: string = '00000001';
  public endingCallNumber: string = '99999999';
  public lastCallNumberUsed: string = '';
  public currentOrg: Organization;
  public completingLocationActionFlags: Array<boolean> = [];
  public completingAction: boolean;
  public currentUser: CurrentUserProfile;
  public routedFromNonCatalogPurchase: boolean = false;
  public orgSellerAccountNumber: OrganizationSellerAccountNumber = new OrganizationSellerAccountNumber();
  public orgSellerAccountNumberCopy: OrganizationSellerAccountNumber;
  public userSellerAccount: UserSellerAccount = new UserSellerAccount();
  public userSellerAccountCopy: UserSellerAccount;
  public contractMinEndDate: Date;
  public showBuyerAccountInfoBlock: boolean = false;

  @ViewChild('locationComponentWrapper')
  public locationComponentWrapper: LcDataWrapperComponent;
  public locationComponentWrapperSettings: LcDataWrapperSettings = {
    id: 'locationComponentWrapper',
    title: 'Supplier Information',
    titleIcon: 'fas fa-map-marked-alt',
    dataFields: [
      {label: 'Name', name: 'name', sortable: true, filterable: true, exportable: false},
      {label: 'State', name: 'address.state', sortable: true, filterable: true, exportable: false},
    ],
    paginationSettings: {
      itemsPerPage: 25
    },
    sortSettings: {
      defaultSortField: 'address.state'
    },
    headerButtons: [],
    showRefresh: false,
    isCollapsible: true
  };
  public addLocationHeaderButton: LcHeaderButton = {
    actionId: 'newSellerLocation',
    text: 'New Location',
    icon: 'fa-plus',
  };
  public locationPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  @ViewChild('sellerAccountInfoForm') public sellerAccountInfoForm: NgForm;
  @ViewChild('pocForm') public pocForm: NgForm;
  public addressForm: NgForm;
  public altAddressForm: NgForm;
  public remitAddressForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public sellerService: SellerService,
              public loginService: LoginService,
              public organizationService: OrganizationService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService,
              public utilService: UtilService,
              private arraySortPipe: ArraySortPipePipe,
              private cdr: ChangeDetectorRef) {
    window.scroll(0, 0);
  }

  public ngOnInit() {
    this.currentUser = this.loginService.getCurrentUser();
    if (this.sellerService.newSeller) {
      this.sellerCopy = new Seller(this.sellerService.currentSeller);
      this.orgSellerAccountNumberCopy = new OrganizationSellerAccountNumber();
      this.addNewLocation();
      this.canChangeName();
      this.loadSellerTypes();
    } else {
      if (this.utilService.isNullOrEmpty(this.sellerService.currentSeller.id)) {
        this.sellerService.currentSeller.locations = [];
        return;
      }
      this.isLoadingSellerLocations = true;
      this.setCallNumbers(this.sellerService.currentSeller, this.sellerService.currentSeller.sellerTypeOrderConfiguration);
      this.sellerService.getSellerLocationsBySellerId(this.sellerService.currentSeller.id)
        .pipe(
          finalize(() => {
            this.isLoadingSellerLocations = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          if (this.sellerService.currentSeller.sellerTypeOrderConfiguration.hasAccountNumberWithBuyer || this.sellerService.currentSeller.sellerTypeOrderConfiguration.hasVendorContract ) {
            this.showBuyerAccountInfoBlock = true;
          }
          this.sellerService.currentSeller.locations = result;
          this.locationsCopy = this.utilService.deepCopy(this.sellerService.currentSeller.locations);
          if (this.locationComponentWrapper) {
            this.locationComponentWrapper.populateDataList(this.sellerService.currentSeller.locations);
          }
          // If you can edit this section then you can add
          if (this.sellerService.canEditLocationSection) {
            this.locationComponentWrapperSettings.headerButtons.push(this.addLocationHeaderButton);
          }
          this.setLocationActionFlags();
        });
    }
    this.getCurrentUserOrg();
    this.getCallNumber();
    this.getOrganizationSellerAccountNumber();
    this.getUserSellerAccount();
    this.showAccountInfoBlock();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngAfterViewChecked(){
    if (this.stateNavigationService.isPreviousState(RouteConstants.ORDER_CATALOG_NON_CATALOG_PURCHASE.name)) {
      this.routedFromNonCatalogPurchase = true;
      this.sellerCopy.sellerTypeRef.sellerType = 'NON';
    }
    this.cdr.detectChanges();
  }

  public getCurrentUserOrg(){
    let organizationId: string;
    if (!this.utilService.isNullOrUndefined(this.currentUser) && !this.utilService.isNullOrUndefined(this.currentUser.profile)){
      organizationId = this.currentUser.profile.currentNodeRef.id;
      this.organizationService.getOrganization(organizationId)
        .pipe(
          finalize(() => {
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
         this.currentOrg = result;
        });
    }
  }

  public getCallNumber(){
    if (!this.sellerService.newSeller && !this.utilService.isNullOrUndefined(this.sellerService.currentSeller)
      && !this.utilService.isNullOrUndefined(this.sellerService.currentSeller.sellerTypeOrderConfiguration)
      && this.sellerService.currentSeller.sellerTypeOrderConfiguration.assignCallNumberToOrders){
      this.sellerService.getCallNumber(this.sellerService.currentSeller.id)
        .pipe(
          finalize(() => {
        }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          const nextCallNumber = result.nextCallNumber;
           if (!this.utilService.isNullOrUndefined(nextCallNumber) && nextCallNumber.toString() !== this.startingCallNumber) {
            this.lastCallNumberUsed = this.padCallNumber(nextCallNumber, '0', 8);
           }
        });
      }
  }

  private padCallNumber (callNumber: string, padChar: string, size: number): string{
    const lastUsedCallNumber: number = +callNumber - 1;
    return (String(padChar).repeat(size) + lastUsedCallNumber).substr( (size * -1), size);
  }

  private addNewLocation() {
    this.sellerService.isAccountLocationFormEnabled = true;
    this.newLocation = true;
    this.locationToEdit = new SellerLocation();
    this.locationToEdit.sellerRef.id = this.sellerCopy.id;
    this.locationToEdit.sellerRef.sellerName = this.sellerCopy.sellerName;
    this.locationToEdit.sellerRef.sellerType = this.sellerCopy.sellerTypeRef.sellerTypeDescription;
    this.locationToEdit.sellerRef.externalIndicator = this.sellerCopy.isExternal;
    // TODO - will add a dropdown of types
    this.locationToEdit.contact.phoneNumbers[0].phoneNumberType = 'WORK';
  }

  public canChangeName() {
    this.isNameChangeAllowed = true;
    if (!this.sellerService.currentSeller.isExternal) {
      this.isNameChangeAllowed = false;
    }
  }

  public cancelLocationEdit() {
    this.newLocation = false;
    this.sellerService.isAccountLocationFormEnabled = false;
    this.sellerService.currentSeller.locations = this.utilService.deepCopy(this.locationsCopy);
  }

  public startLocationDeletion(index){
    this.isDeletingSellerLocation = true;
    this.completingLocationActionFlags[index] = true;
  }

  public deleteLocation(location: SellerLocation) {
    this.completingAction = true;
    this.isDeletingSellerLocation = true;
    this.locationComponentWrapperSettings.headerButtons = [];
    this.sellerService.deleteSellerLocation(location.id)
      .pipe(
        finalize(() => {
          this.completingAction = false;
          this.isDeletingSellerLocation = false;
          this.locationComponentWrapperSettings.headerButtons.push(this.addLocationHeaderButton);
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.sellerService.currentSeller.locations = result;
        this.locationsCopy = result;
        this.locationComponentWrapper.populateDataList(this.sellerService.currentSeller.locations);
        this.setLocationActionFlags();
        this.notificationService.successMsg('Supplier Address successfully removed');
      });
  }

  public editLocationSection(location: SellerLocation) {
    this.sellerCopy = this.utilService.deepCopy(this.sellerService.currentSeller);
    this.locationToEdit = location;
    this.sellerService.isAccountLocationFormEnabled = true;
  }

  public headerButtonClicked(actionId: string): void {
    if (actionId === 'newSellerLocation') {
      this.addNewLocation();
    }
  }

  public locationsDataDisplayUpdated(data: any): void {
    this.sellerService.currentSeller.locations = data.length ? data : [];
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public goToInformationEditMode() {
    if (this.sellerService.isAccountLocationFormEnabled || this.sellerService.isAccountAuthorizedSupplierFormEnabled) {
      this.notificationService.warningMsg('Another section is being edited.  Only one section may be edited at a time');
    } else {
      this.sellerCopy = this.utilService.deepCopy(this.sellerService.currentSeller);
      this.orgSellerAccountNumberCopy = this.utilService.deepCopy(this.orgSellerAccountNumber);
      this.userSellerAccountCopy = this.utilService.deepCopy(this.userSellerAccountCopy);
      this.sellerService.isAccountInfoFormEnabled = true;
      this.pickOrderSubmissionType();
      this.locationComponentWrapperSettings.headerButtons = [];
      this.canChangeName();
      this.loadSellerTypes();
    }
  }

  public cancelInformationEdit() {
    if (this.sellerService.canEditLocationSection) {
      this.locationComponentWrapperSettings.headerButtons.push(this.addLocationHeaderButton);
    }
    this.sellerService.isAccountInfoFormEnabled = false;
    this.setContractMinDate();
    this.pickOrderSubmissionType();
  }

  public confirmDeleteSeller() {
    this.sellerService.confirmingDelete = true;
  }

  public cancelDeleteSeller() {
    this.sellerService.confirmingDelete = false;
  }

  public deleteSeller() {
    this.notificationService.successMsg('The Seller has been deleted');
    this.sellerService.isDeleted = true;
    this.sellerService.confirmingDelete = false;
  }

  public getSellerTypeOrderConfiguration(sellerType) {
    this.isLoadingSellerTypes = true;
    this.sellerService.getSellerTypeOrderConfiguration(sellerType)
      .pipe(
        finalize(() => {
          this.isLoadingSellerTypes = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.sellerCopy.sellerTypeOrderConfiguration = result;
        this.showAccountInfoBlock();
        if (this.sellerService.isAccountInfoFormEnabled) {
          this.sellerCopy.isPurchaseCardEligible = result.requirePurchaseCard;
          this.setCallNumbers(this.sellerCopy, this.sellerCopy.sellerTypeOrderConfiguration);
          if (this.sellerService.newSeller){
            this.sellerCopy.isActive = true;
          }
        }
        if (this.sellerCopy.sellerTypeOrderConfiguration.printSubmissionFormDefault && this.utilService.isNullOrEmpty(this.sellerCopy.printSubmissionFormType)) {
          this.sellerCopy.printSubmissionFormType = this.sellerCopy.sellerTypeOrderConfiguration.printSubmissionFormDefault;
        } else {
          this.sellerCopy.printSubmissionFormType = '';
        }
        setTimeout(() => {
          if (this.sellerCopy.sellerTypeOrderConfiguration.showTewlsIndicator) {
            this.sellerCopy.tewlsIndicator = true;
          }
        }, 250);
      });
  }

  public pickSellerType(type: SellerType) {
    if (!this.routedFromNonCatalogPurchase) {
      this.sellerAccountInfoForm.resetForm();
    }
    if (!this.utilService.isNullOrUndefined(type)) {
      this.sellerCopy.sellerTypeRef.sellerType = type.sellerType;
      this.sellerCopy.sellerTypeRef.sellerTypeDescription = type.sellerTypeDescription;
      this.sellerCopy.sellerTypeRef.isExternal = type.isExternal;
      this.sellerCopy.sellerTypeRef.id = type.id;
      this.getSellerTypeOrderConfiguration(type.sellerType);
      this.sellerCopy.submissionFormType = '';
    } else {
      this.sellerCopy.sellerTypeRef = new SellerTypeRef();
    }
  }

  public pickPrintSubmissionFormType(formType: string) {
    this.sellerCopy.printSubmissionFormType = formType;
  }

  public pickOrderSubmissionType() {
    if (this.sellerCopy.submissionFormType == 'EDI-MILS') {
      this.submissionFormTypeRequired = true;
    }
    else {
      this.submissionFormTypeRequired = false;
    }
  }

  public saveInformationSection() {
    if (this.isFormIsValid()) {
      this.isSavingSeller = true;
      this.sellerService.save(this.sellerCopy)
        .pipe(
          finalize(() => {
            this.sellerService.isAccountInfoFormEnabled = false;
            this.isSavingSeller = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.sellerService.currentSeller = result;
         if (this.sellerService.currentSeller.sellerTypeOrderConfiguration.hasAccountNumberWithBuyer || this.sellerService.currentSeller.sellerTypeOrderConfiguration.hasVendorContract ) {
            this.saveOrganizationSellerAccountNumber(result.id);
          }
          if (this.sellerService.currentSeller.sellerTypeOrderConfiguration.hasUserAccountNumber) {
            this.saveUserSellerAccount();
          }
          if (this.sellerService.canEditLocationSection) {
            this.locationComponentWrapperSettings.headerButtons.push(this.addLocationHeaderButton);
          }
        });
    }
  }

  public saveNewSeller() {
    if (this.isFormIsValid() && this.isLocationFormValid()) {
      this.isSavingSeller = true;
      this.sellerService.saveNewSeller(this.sellerCopy)
        .pipe(
          finalize(() => {
            this.isSavingSeller = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.sellerService.newSeller = false;
          this.sellerService.resetStates();
          this.sellerService.currentSeller = result;
          this.saveLocationSection();
          if (!this.utilService.isNullOrUndefined(this.sellerService.currentSeller.sellerTypeOrderConfiguration)
            && (this.sellerService.currentSeller.sellerTypeOrderConfiguration.hasAccountNumberWithBuyer || this.sellerService.currentSeller.sellerTypeOrderConfiguration.hasVendorContract)
            && !this.utilService.isNullOrUndefined(this.orgSellerAccountNumber.accountNumber)) {
            this.saveOrganizationSellerAccountNumber(result.id);
          }
          if (!this.utilService.isNullOrUndefined(this.sellerService.currentSeller.sellerTypeOrderConfiguration)
            && this.sellerService.currentSeller.sellerTypeOrderConfiguration.hasUserAccountNumber
            && !this.utilService.isNullOrUndefined(this.userSellerAccount.accountNumber)) {
            this.saveUserSellerAccount();
          }
          if (this.sellerService.canEditLocationSection) {
            this.locationComponentWrapperSettings.headerButtons.push(this.addLocationHeaderButton);
          }
          if (this.routedFromNonCatalogPurchase) {
            this.sellerService.nonContractedSeller = result;
            this.sellerService.isRoutingBackFromSellerDetail = true;
            this.stateNavigationService.navigateTo(RouteConstants.ORDER_CATALOG_NON_CATALOG_PURCHASE);
          }
        });
    }
  }

  public saveLocationSection() {
    if (this.isLocationFormValid()) {
      this.isLoadingSellerLocations = true;

      this.locationToEdit.sellerRef.id = this.sellerService.currentSeller.id;
      this.locationToEdit.sellerRef.sellerName = this.sellerService.currentSeller.sellerName;
      this.locationToEdit.sellerRef.sellerType = this.sellerService.currentSeller.sellerTypeRef.sellerTypeDescription;
      this.locationToEdit.sellerRef.externalIndicator = this.sellerService.currentSeller.isExternal;

      this.sellerService.saveLocation(this.locationToEdit)
        .pipe(
          finalize(() => {
            this.isLoadingSellerLocations = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.sellerService.isAccountLocationFormEnabled = false;
          this.sellerService.currentSeller.locations = result;
          this.locationsCopy = this.utilService.deepCopy(this.sellerService.currentSeller.locations);
        });
    }
  }

  public trackByLocationId(index: number, location: SellerLocation) {
    return location.id;
  }

  private isFormIsValid() {
    let isValid = true;
    if (this.sellerAccountInfoForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.sellerAccountInfoForm));
      isValid = false;
    }
    if (this.sellerCopy.minimumOrderValue > this.sellerCopy.maximumOrderValue) {
      this.notificationService.errorMsg('The minimum order value cannot be greater than the maximum order value');
      isValid = false;
    }
    return isValid;
  }

  private isLocationFormValid() {
    let isValid = true;
    if (this.addressForm && this.addressForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.addressForm));
      isValid = false;
    }
    if (this.altAddressForm && this.altAddressForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.altAddressForm));
      isValid = false;
    }
    if (this.remitAddressForm && this.remitAddressForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.remitAddressForm));
      isValid = false;
    }
    if (this.pocForm && this.pocForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.pocForm));
      isValid = false;
    }
    return isValid;
  }

  private loadSellerTypes() {
    this.isLoadingSellerTypes = true;
    this.sellerService.getSellerTypes()
      .pipe(
        finalize(() => {
          this.isLoadingSellerTypes = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        const filter = result.filter(type => type.isExternal);
        this.sellerTypes = this.arraySortPipe.transform(filter, 'sellerTypeDescription');
        if (this.routedFromNonCatalogPurchase) {
          const nonSellerType = this.sellerTypes.filter(type => type.sellerType === 'NON')[0];
          this.pickSellerType(nonSellerType);
        }
      });
  }

  public setCallNumbers(seller: Seller, sellerTypeOrderConfiguration: SellerTypeOrderConfiguration){
    if (sellerTypeOrderConfiguration.assignCallNumberToOrders) {
      if (this.utilService.isStringNullOrEmpty(seller.startingCallNumber)) {
        seller.startingCallNumber = this.startingCallNumber;
      }
      if (this.utilService.isStringNullOrEmpty(seller.endingCallNumber)) {
        seller.endingCallNumber = this.endingCallNumber;
      }
    } else {
      seller.startingCallNumber = '';
      seller.endingCallNumber = '';
    }
  }

  public setLocationActionFlags(){
    this.completingLocationActionFlags = [];
    if (this.sellerService.currentSeller.locations != null) {
      for (let i = 0; i < this.sellerService.currentSeller.locations.length; i++) {
        this.completingLocationActionFlags.push(false);
      }
    }
  }

  public showLocationDeleteActionButtons(index){
    let show = false;
    if (this.completingLocationActionFlags[index]){
      show = true;
    }
    return show;
  }

  public completeAction(index){
    this.completingAction = false;
    this.isDeletingSellerLocation = false;
    this.completingLocationActionFlags[index] = false;
  }

  private getOrganizationSellerAccountNumber(){
    if (!this.sellerService.newSeller && !this.utilService.isNullOrUndefined(this.sellerService.currentSeller)
      && !this.utilService.isNullOrUndefined(this.sellerService.currentSeller.sellerTypeOrderConfiguration)
      && (this.sellerService.currentSeller.sellerTypeOrderConfiguration. hasAccountNumberWithBuyer|| this.sellerService.currentSeller.sellerTypeOrderConfiguration.hasVendorContract)){
      this.sellerService.getOrganizationSellerAccountNumber(this.sellerService.currentSeller.id)
        .pipe(
          finalize(() => {
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.orgSellerAccountNumber = result;
          if (this.utilService.isNullOrUndefined(this.orgSellerAccountNumber)) {
            this.orgSellerAccountNumber = new OrganizationSellerAccountNumber();
          }
          this.orgSellerAccountNumberCopy = this.utilService.deepCopy(this.orgSellerAccountNumber);
          this.setContractMinDate();
        });
    }
  }

  private saveOrganizationSellerAccountNumber(sellerId: string){
    this.orgSellerAccountNumber.sellerRef = new SellerRef();
    this.orgSellerAccountNumber.sellerRef.id = sellerId;
    this.orgSellerAccountNumber.contractNumber = this.orgSellerAccountNumberCopy.contractNumber;
    this.orgSellerAccountNumber.contractStartDate = this.orgSellerAccountNumberCopy.contractStartDate;
    this.orgSellerAccountNumber.contractEndDate = this.orgSellerAccountNumberCopy.contractEndDate;
    this.sellerService.saveOrganizationSellerAccountNumber(this.orgSellerAccountNumber)
      .pipe(
        finalize(() => {
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.orgSellerAccountNumber = result;
        this.orgSellerAccountNumberCopy = this.utilService.deepCopy(this.orgSellerAccountNumber);
      });
  }

  private getUserSellerAccount(){
    if (!this.sellerService.newSeller && !this.utilService.isNullOrUndefined(this.sellerService.currentSeller)
    && !this.utilService.isNullOrUndefined(this.sellerService.currentSeller.sellerTypeOrderConfiguration)
    && this.sellerService.currentSeller.sellerTypeOrderConfiguration.hasUserAccountNumber){
      this.sellerService.getUserSellerAccountNumber(this.sellerService.currentSeller.id)
        .pipe(
          finalize(() => {
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.userSellerAccount = result;
          if (this.utilService.isNullOrUndefined(this.userSellerAccount)) {
            this.userSellerAccount = new UserSellerAccount();
          }
          this.userSellerAccountCopy = this.utilService.deepCopy(this.userSellerAccount);
        });
    }
  }

  private saveUserSellerAccount(){
    this.userSellerAccount.sellerRef.id = this.sellerService.currentSeller.id;
    this.sellerService.saveUserSellerAccount(this.userSellerAccount)
      .pipe(
        finalize(() => {
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.userSellerAccount = this.utilService.deepCopy(result);
        this.userSellerAccountCopy = this.utilService.deepCopy(this.userSellerAccount);
      });
  }

  public setStartDate(startDate?): void {
    if (this.utilService.isValidDate(startDate)) {
      const originalStartDate = this.utilService.deepCopy(startDate);
      this.contractMinEndDate = startDate;
      this.contractMinEndDate.setDate(this.contractMinEndDate.getDate() + 1);
      this.orgSellerAccountNumberCopy.contractStartDate = originalStartDate;
      this.orgSellerAccountNumberCopy.contractEndDate = null;
    } else {
      this.orgSellerAccountNumberCopy.contractStartDate = null;
      this.orgSellerAccountNumberCopy.contractEndDate = null;
    }
  }

  private showAccountInfoBlock() {
    this.showBuyerAccountInfoBlock = false;
    let sellerConfig: SellerTypeOrderConfiguration;
    if (!this.utilService.isNullOrEmpty(this.sellerCopy.id || this.sellerService.newSeller)){
      sellerConfig = this.sellerCopy.sellerTypeOrderConfiguration;
    } else if (!this.utilService.isNullOrEmpty(this.sellerService.currentSeller)){
      sellerConfig = this.sellerService.currentSeller.sellerTypeOrderConfiguration
    }
    if (!this.utilService.isNullOrUndefined(sellerConfig) &&
      (sellerConfig.hasAccountNumberWithBuyer ||
      sellerConfig.hasUserAccountNumber ||
      sellerConfig.hasVendorContract ||
      sellerConfig.assignCallNumberToOrders)) {
      this.showBuyerAccountInfoBlock = true;
    }
  }

  private setContractMinDate(){
    if (!this.utilService.isNullOrUndefined(this.orgSellerAccountNumber.contractStartDate)) {
      this.contractMinEndDate = new Date (this.orgSellerAccountNumber.contractStartDate);
      this.contractMinEndDate.setDate(this.contractMinEndDate.getDate() + 1);
    }
  }
}
