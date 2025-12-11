import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AssetService} from '../../services/asset.service';
import {Asset} from '../../models/asset.model';
import {takeUntil, tap} from 'rxjs/operators';
import {Observable, Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {AssetAcquisitionInformation} from '../../models/asset-acquisition-information.model';
import {AssetWarranty} from '../../models/asset-warranty.model';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {BusinessContactRef} from '../../../../utilities/business-contacts/models/business-contact-ref.model';
import {AssetBusinessContact} from '../../models/asset-business-contact.model';
import {Contact, PhoneNumber} from '@lc-app-models';
import {Address} from '../../../classification/manufacturer/models/address.model';
import {NgForm} from '@angular/forms';
import {MaintenanceContractInformation} from '../../models/maintenance-contract-information.model';
import {AssetApiService} from '../../services/asset-api.service';
import {RealPropertyAsset} from '../../models/real-property-asset.model';
import {TextValue} from '../../../../../models/text-value.model';
import {AssetCostSummary} from '../../models/asset-cost-summary.model';

@Component({
  selector: 'lc-acquisition',
  templateUrl: './acquisition.component.html'
})
export class AcquisitionComponent implements OnInit , OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public assetCopy: Asset;
  public maintenanceContractInformation: MaintenanceContractInformation = new  MaintenanceContractInformation();
  public businessContactRefOptions: Array<BusinessContactRef> = [];
  public manufacturerNames: string[];
  public manufacturerNamesOptions: TextValue[];
  public collapseCost: boolean = false;
  public collapseMaintenanceContract: boolean = false;
  public collapseProduct: boolean = false;
  public collapseWarranty: boolean = false;
  public isEditingCost: boolean = false;
  public isEditingMaintenanceContract: boolean = false;
  public isEditingProduct: boolean = false;
  public isEditingWarranty: boolean = false;
  public isAssetCostLoading: boolean = false;
  public isRequired: boolean = false;
  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;
  public durationTypes: string[] = ['Days', 'Months', 'Years'];
  public assetCostSummary: AssetCostSummary = new AssetCostSummary();

  public vendorOptions: BusinessContactRef[] = [];
  public existingVendor: AssetBusinessContact = new AssetBusinessContact();
  public selectedVendor: AssetBusinessContact = new AssetBusinessContact();
  public isVendorOptionsLoading: boolean = false;

  public contactOptions: Contact[] = [];
  public existingContact: AssetBusinessContact = new AssetBusinessContact();
  public selectedContact: Contact;
  public isContactsLoading: boolean = false;

  @ViewChild('editMaintenanceContractForm') public editMaintenanceContractForm: NgForm;

  constructor(public assetRecordApiService: AssetApiService,
              public assetService: AssetService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.initializeAcquisition();
    this.utilService.subscribeToRefresh(this.destroy$,
      this.assetService.refreshAcquisitionInformation$,
      this.initializeAcquisition.bind(this));
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToEditCost(): void {
    this.initializeAcquisition();
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.isEditingCost = true;
    this.assetService.editingAnyComponent = true;
  }

  public cancelEditCost(): void {
    this.assetService.selectedAsset = this.assetCopy;
    this.isEditingCost = false;
    this.assetService.editingAnyComponent = false;
  }

  public saveCost(): void {
    this.assetService.saveAssetCost(this.assetService.selectedAsset.id, this.assetService.selectedAsset.acquisitionInformation)
      .pipe(takeUntil(this.destroy$))
      .subscribe((asset) => {
        this.assetService.selectedAsset.acquisitionInformation = asset.acquisitionInformation;
        this.notificationService.successMsg('Cost information saved');
        this.isEditingCost = false;
        this.assetService.editingAnyComponent = false;
      });
  }

  public goToEditWarranty(): void {
    this.initializeAcquisition();
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.loadVendors();
    this.loadContacts(this.existingVendor.businessContactRef);

    if (!this.utilService.isArrayNullOrEmpty(this.existingContact.contacts)) {
      const contact: Contact = this.existingContact.contacts
        .find(contact => contact.contactId === this.assetService.selectedAsset.acquisitionInformation.contractPoc);
      if (contact) {
        this.selectedContact = this.utilService.deepCopy(contact);
      }
    }

    if (!this.selectedContact) {
      this.selectedContact = new Contact();
    }
    this.isEditingWarranty = true;
    this.assetService.editingAnyComponent = true;
  }

  public cancelEditWarranty(): void {
    this.assetService.selectedAsset = this.assetCopy;
    this.isEditingWarranty = false;
    this.assetService.editingAnyComponent = false;
  }

  public onEditProductInformation() {
    this.initializeProductInformation();
    this.loadManufacturerNames();
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.isEditingProduct = true;
    this.assetService.editingAnyComponent = true;
  }

  public onCancelProductEdit() {
    this.isEditingProduct = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public onSaveProductInformation(): void {
    if (this.assetService.selectedAsset.assetType === this.assetService.MEDICAL_EQUIPMENT) {
      this.assetRecordApiService.saveMEProductInformation(this.assetService.selectedAsset.id, this.assetService.selectedAsset.productInformation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
          this.assetService.selectedAsset = asset;
          this.notificationService.successMsg('Product Information saved');
          this.isEditingProduct = false;
          this.assetService.editingAnyComponent = false;
        });
    } else if (this.assetService.selectedAsset.assetType === this.assetService.REAL_PROPERTY_EQUIPMENT) {
      this.assetRecordApiService.saveRPEProductInformation(this.assetService.selectedAsset.id, this.assetService.selectedAsset.realPropertyAsset)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
          this.assetService.selectedAsset = asset;
          this.notificationService.successMsg('Product Information saved');
          this.isEditingProduct = false;
          this.assetService.editingAnyComponent = false;
        });
    }
  }

  public saveWarranty(): void {
    this.assetService.selectedAsset.acquisitionInformation.vendorContactId = this.selectedVendor.businessContactRef ? this.selectedVendor.businessContactRef.id : null;
    this.assetService.selectedAsset.acquisitionInformation.contractPoc = this.selectedContact.contactId ? this.selectedContact.contactId : null;
    if (this.utilService.isStringNullOrEmpty(this.assetService.selectedAsset.acquisitionInformation.warranty.warrantyLaborCalendarType)) {
      this.assetService.selectedAsset.acquisitionInformation.warranty.warrantyLaborCalendarType = null;
    }
    if (this.utilService.isStringNullOrEmpty(this.assetService.selectedAsset.acquisitionInformation.warranty.warrantyPartsCalendarType)) {
      this.assetService.selectedAsset.acquisitionInformation.warranty.warrantyPartsCalendarType = null;
    }
    this.assetService.saveAssetWarranty(this.assetService.selectedAsset.id, this.assetService.selectedAsset.acquisitionInformation)
      .pipe(takeUntil(this.destroy$))
      .subscribe((asset) => {
        this.assetService.selectedAsset.acquisitionInformation = asset.acquisitionInformation;
        this.notificationService.successMsg('Warranty information saved');
        this.getExistingVendor();
        this.getExistingContact();
        this.isEditingWarranty = false;
        this.assetService.editingAnyComponent = false;
      });
  }

  public initializeAcquisition(): void {
    if (!this.assetService.selectedAsset.acquisitionInformation) {
      this.assetService.selectedAsset.acquisitionInformation = new AssetAcquisitionInformation();
    }
    if (!this.assetService.selectedAsset.acquisitionInformation.warranty) {
      this.assetService.selectedAsset.acquisitionInformation.warranty = new AssetWarranty();
    }
    this.getExistingVendor();
    this.getExistingContact();
    this.loadActualCosts();
  }

  public businessContactValueChanged(businessContactRef: BusinessContactRef): void {
    this.selectedContact = new Contact();
    this.loadContacts(businessContactRef);
  }

  public setSelectedContact(selectedContact: Contact) {
    if (selectedContact) {
      this.selectedContact = this.utilService.deepCopy(selectedContact);
    } else {
      this.selectedContact = new Contact();
    }
  }

  public getExistingVendor(): void {
    if (!this.utilService.isNullOrEmpty(this.assetService.selectedAsset.acquisitionInformation.vendorContactId)) {
      this.assetService.getAssetContactByBusinessContactId(this.assetService.selectedAsset.acquisitionInformation.vendorContactId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(assetContact => {
          if (assetContact) {
            this.existingVendor = assetContact;
          } else {
            this.existingVendor = new AssetBusinessContact();
          }
        });
    } else {
      this.existingVendor = new AssetBusinessContact();
    }
  }

  public getExistingContact(): void {
    if (!this.utilService.isNullOrEmpty(this.assetService.selectedAsset.acquisitionInformation.contractPoc)) {
      this.assetService.getAssetContactByContactId(this.assetService.selectedAsset.acquisitionInformation.contractPoc)
        .pipe(takeUntil(this.destroy$))
        .subscribe(assetContact => {
          if (assetContact) {
            this.existingContact = assetContact;
          } else {
            this.existingContact = new AssetBusinessContact();
          }
        });
    } else {
      this.existingContact = new AssetBusinessContact();
    }
  }

  public loadVendors(): void {
    this.isVendorOptionsLoading = true;
    this.assetService.getBusinessContactRefs(true).pipe(
      tap(() => this.isVendorOptionsLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(businessContacts => {
      this.vendorOptions = this.utilService.sortByName(businessContacts, 'name');
    });
  }

  public loadContacts(businessContactRef: BusinessContactRef): void {
    if (businessContactRef) {
      this.isContactsLoading = true;
      this.assetService.getAssetContactByBusinessContactId(businessContactRef.id).pipe(
        tap(() => this.isContactsLoading = false),
        takeUntil(this.destroy$)
      ).subscribe(businessContact => {
        this.selectedVendor = businessContact;
        this.contactOptions = this.utilService.sortByName(businessContact.contacts, 'lastName').map((contact: Contact) => {
          return {
            ...contact,
            text: this.formatDropdownDisplayText(contact),
            value: contact.contactId
          };
        });
      });
    } else {
      this.selectedVendor = new AssetBusinessContact();
      this.contactOptions = [];
    }
  }

  public loadActualCosts(): void {
    this.isAssetCostLoading = true;

    this.assetRecordApiService.getAssetCostSummaryByAssetId(this.assetService.selectedAsset.id).subscribe(assetCostSummary => {
      if (assetCostSummary) {
        this.assetCostSummary = assetCostSummary;
      }
      this.isAssetCostLoading = false;
    });
  }

  public formatAddress(address: Address): string {
    let formattedAddress: string = '';
    let line1: string = '';
    let line2: string = '';
    if (!this.utilService.isNullOrEmpty(address)) {
      line1 = this.getAddressFirstLine(address);
      line2 = this.getAddressSecondLine(address);

      if (!this.utilService.isNullOrEmpty(line1)) {
        formattedAddress = '<span>' + line1 + '</span>';
      }
      if (!this.utilService.isNullOrEmpty(line1) && !this.utilService.isNullOrEmpty(line2)) {
        formattedAddress += '<br>';
      }
      if (!this.utilService.isNullOrEmpty(line2)) {
        formattedAddress += '<span>' + line2 + '</span>';
      }
    }
    return formattedAddress;
  }

  public formatPhones(phones: Array<PhoneNumber>): string {
    let formattedPhones: string = '';
    if (!this.utilService.isNullOrEmpty(phones)) {
      phones.forEach(phone => {
        if (!this.utilService.isNullOrEmpty(formattedPhones)) {
          formattedPhones += '<br>';
        }
        formattedPhones += ('<span>(' + phone.phoneNumberType + ') ' + phone.value + '</span>');
      });
    }
    return formattedPhones;
  }

  public formatWebSite(website: string): string {
    let formattedWebsite: string = '';
    if (!this.utilService.isNullOrEmpty(website)) {
      formattedWebsite += '<span><a target="_blank" href="' + (website.toLowerCase().indexOf('https') > -1 ? website : 'https://' + website) + '">' + website + '</a></span>';
    }
    return formattedWebsite;
  }

  public getAddressFirstLine(address: Address): string {
    let line: string = '';
    if (address.title) {
      line += address.title;
      if (address.line1 || address.line2) {
        line += ', ';
      }
    }
    if (address.line1) {
      line += address.line1;
      if (address.line2) {
        line += ', ';
      }
    }
    if (address.line2) {
      line += address.line2;
    }

    return line;
  }

  public getAddressSecondLine(address: Address): string {
    let line: string = '';
    if (address.city) {
      line += address.city;
      if (
        this.utilService.isNullOrEmpty(address.state) && (
        address.zip ||
        address.country)
      ) {
        line += ', ';
      } else {
        line += ' ';
      }
    }
    if (address.state) {
      line += address.state;
      if (address.zip || address.country) {
        line += ', ';
      }
    }
    if (address.zip) {
      line += address.zip;
      if (address.country) {
        line += ', ';
      }
    }
    if (address.country) {
      line += address.country;
    }
    return line;
  }

  public onCancelEditMaintenanceContractInformation() {
    this.isEditingMaintenanceContract = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public onEditMaintenanceContract() {
    this.isEditingMaintenanceContract = true;
    this.assetService.editingAnyComponent = true;
    this.initializeMaintenanceContract();
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);

  }

  public onMaintenanceContractFormChange() {
    let controlCount = 0;
    let dataCount = 0;

    Object.keys(this.editMaintenanceContractForm.controls).forEach(key => {
      controlCount++;
      if (this.editMaintenanceContractForm.controls[key].value) {
        dataCount++;
      }
    });

    this.isRequired = !(dataCount === 0 || dataCount === controlCount);
  }

  public onSaveMaintenanceContractInformation() {
    if (this.editMaintenanceContractForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editMaintenanceContractForm));
    } else if (this.isValidDates()) {
      this.maintenanceContractInformation.contractNumber = this.assetService.selectedAsset.maintenanceContractInformation.contractNumber;
      this.maintenanceContractInformation.contractTitle = this.assetService.selectedAsset.maintenanceContractInformation.contractTitle;
      this.maintenanceContractInformation.contractorPoc = this.assetService.selectedAsset.maintenanceContractInformation.contractorPoc;
      this.maintenanceContractInformation.endDate = this.assetService.selectedAsset.maintenanceContractInformation.endDate;
      this.maintenanceContractInformation.startDate = this.assetService.selectedAsset.maintenanceContractInformation.startDate;

      this.assetRecordApiService.saveAssetMaintenanceContractInformation(this.assetService.selectedAsset.id, this.maintenanceContractInformation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
          if (asset.acquisitionInformation) {
            this.assetService.selectedAsset.acquisitionInformation = asset.acquisitionInformation;
          }

          this.notificationService.successMsg('Maintenance Contract information saved');
          this.getExistingVendor();
          this.getExistingContact();
          this.isEditingMaintenanceContract = false;
          this.assetService.editingAnyComponent = false;
        });
    }
  }

  private formatDropdownDisplayText(contact: Contact): string {
    let returnValue: string = '';
    returnValue += this.formatLastNameFirst(contact.firstName, contact.lastName);
    if (!this.utilService.isNullOrEmpty(contact.dutyTitle)) {
      returnValue += (' - ' + contact.dutyTitle);
    }
    return returnValue;
  }

  private formatLastNameFirst(firstName: string, lastName: string): string {
    let fullName: string = (!this.utilService.isNullOrEmpty(lastName) ? lastName : '');
    fullName += (!this.utilService.isNullOrEmpty(fullName) && !this.utilService.isNullOrEmpty(firstName) ? ', ' : '');
    fullName += (!this.utilService.isNullOrEmpty(firstName) ? firstName : '');
    return fullName;
  }

  private getMEManufacturerNames(): Observable<Array<string>> {
    return this.assetRecordApiService.getMEManufacturerNames();
  }

  private getRPEManufacturerNames(): Observable<Array<BusinessContactRef>> {
    return this.assetRecordApiService.getRPEManufacturerNames();
  }

  private initializeMaintenanceContract(): void {
    if (!this.assetService.selectedAsset.maintenanceContractInformation) {
      this.assetService.selectedAsset.maintenanceContractInformation = new MaintenanceContractInformation();
    }
  }

  private initializeProductInformation(): void {
    if (!this.assetService.selectedAsset.realPropertyAsset) {this.assetService.selectedAsset.realPropertyAsset = new RealPropertyAsset(); }
    if (!this.assetService.selectedAsset.realPropertyAsset.manufacturerBusinessContactRef) {
      this.assetService.selectedAsset.realPropertyAsset.manufacturerBusinessContactRef = new BusinessContactRef();
    }
  }

  private isValidDates(): boolean {
    let isValid = true;
    if (this.assetService.selectedAsset.maintenanceContractInformation.endDate < this.assetService.selectedAsset.maintenanceContractInformation.startDate) {
      isValid = false;
      this.notificationService.errorMsgWithHtml('End Date cannot come before Start Date');
    }

    return isValid;
  }

  private loadManufacturerNames() {
    this.assetService.loadingManufacturerNames = true;
    if (this.assetService.selectedAsset.assetType === this.assetService.MEDICAL_EQUIPMENT) {
      this.getMEManufacturerNames().pipe(takeUntil(this.destroy$)).subscribe((manufacturerNames: Array<string>) => {
        if (manufacturerNames && manufacturerNames.length > 0) {
          this.manufacturerNames = this.utilService.sortByName(manufacturerNames, 'manufacturerName');
          this.manufacturerNamesOptions = this.manufacturerNames.map(manufacturerName => {
            return {
              text: manufacturerName,
              value: manufacturerName
            };
          });
        }
      });
    } else if (this.assetService.selectedAsset.assetType === this.assetService.REAL_PROPERTY_EQUIPMENT) {
      this.getRPEManufacturerNames().pipe(takeUntil(this.destroy$)).subscribe((businessContactRefs: Array<BusinessContactRef>) => {
        if (businessContactRefs && businessContactRefs.length > 0) {
          this.businessContactRefOptions = this.utilService.sortByName(businessContactRefs, 'name');
        }
      });
    }

    this.assetService.loadingManufacturerNames = false;
  }
}
