import {Component, OnDestroy, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';
import {AssetBusinessContact} from '../../../../asset-management/models/asset-business-contact.model';
import {Contact, PhoneNumber} from '@lc-app-models';
import {BusinessContactRef} from '../../../../../utilities/business-contacts/models/business-contact-ref.model';
import {takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {AssetAcquisitionInformation} from '../../../../asset-management/models/asset-acquisition-information.model';
import {AssetWarranty} from '../../../../asset-management/models/asset-warranty.model';
import {MedicalEquipmentApiService} from '../../../services/medical-equipment-api.service';
import {AssetCostSummary} from '../../../../asset-management/models/asset-cost-summary.model';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-contract-warranty',
  templateUrl: './contract-warranty.component.html'
})

export class ContractWarrantyComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public assetCostSummary: AssetCostSummary = new AssetCostSummary();
  public businessContactOptions: Contact[] = [];
  public businessOptions: BusinessContactRef[] = [];
  public equipmentCopy: Asset;
  public existingVendorContact: AssetBusinessContact = new AssetBusinessContact();
  public selectedContact: Contact = new Contact();
  public selectedVendorContact: AssetBusinessContact = new AssetBusinessContact();

  public collapsed: boolean = false;
  public isAssetCostLoading: boolean = false;
  public isBusinessOptionsLoading: boolean;
  public isContractWarrantyEditing: boolean = false;
  public isLoadingCommonModels: boolean = false;
  public isPersonnelLoading: boolean;

  public durationTypes: string[] = ['Days', 'Months', 'Years'];

  constructor(public medicalEquipmentApiService: MedicalEquipmentApiService,
              public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService,
              private notificationService: NotificationService) { }

  public ngOnInit() {
    this.initializeAcquisition();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public businessContactValueChanged(businessContactRef: BusinessContactRef): void {
    this.selectedContact = new Contact();
    this.loadPersonnel(businessContactRef);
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

  public onCancelWarrantyEdit() {
    this.isContractWarrantyEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditWarrantyInformation() {
    this.isContractWarrantyEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.initializeAcquisition();
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
    this.loadPersonnel(this.existingVendorContact.businessContactRef);
    this.loadBusinessContacts();
    if (!this.utilService.isArrayNullOrEmpty(this.existingVendorContact.contacts)) {
      const contact: Contact = this.existingVendorContact.contacts
        .find(contact => contact.contactId === this.medicalEquipmentService.selectedEquipment.acquisitionInformation.vendorContactId);
      if (contact) {
        this.selectedContact = this.utilService.deepCopy(contact);
      }
    }
  }

  /*public onEditContractWarrantyInformation() {
    this.isContractWarrantyEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }*/

  public onSaveWarrantyInformation() {
    this.isContractWarrantyEditing = false;

    this.medicalEquipmentService.selectedEquipment.acquisitionInformation.vendorContactId = this.selectedContact.contactId;
    if (this.utilService.isStringNullOrEmpty(this.medicalEquipmentService.selectedEquipment.acquisitionInformation.warranty.warrantyLaborCalendarType)) {
      this.medicalEquipmentService.selectedEquipment.acquisitionInformation.warranty.warrantyLaborCalendarType = null;
    }
    if (this.utilService.isStringNullOrEmpty(this.medicalEquipmentService.selectedEquipment.acquisitionInformation.warranty.warrantyPartsCalendarType)) {
      this.medicalEquipmentService.selectedEquipment.acquisitionInformation.warranty.warrantyPartsCalendarType = null;
    }
    this.medicalEquipmentService.saveMEAssetWarranty(this.medicalEquipmentService.selectedEquipment.id, this.medicalEquipmentService.selectedEquipment.acquisitionInformation)
      .pipe(takeUntil(this.destroy$))
      .subscribe((asset) => {
        this.medicalEquipmentService.selectedEquipment.acquisitionInformation = asset.acquisitionInformation;
        this.notificationService.successMsg('Warranty information saved');
        this.getExistingContact();
        this.isContractWarrantyEditing = false;
        this.medicalEquipmentService.editingAnyComponent = false;
      });
  }

  public setSelectedContact(selectedContact: Contact) {
    if (selectedContact) {
      this.selectedContact = this.utilService.deepCopy(selectedContact);
    } else {
      this.selectedContact = new Contact();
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

  private getExistingContact() {
    if (!this.utilService.isNullOrEmpty(this.medicalEquipmentService.selectedEquipment.acquisitionInformation.vendorContactId)) {
      this.medicalEquipmentApiService.getMEAssetContactByContactId(this.medicalEquipmentService.selectedEquipment.acquisitionInformation.vendorContactId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(assetContact => {
          if (assetContact) {
            this.existingVendorContact = assetContact;
          } else {
            this.existingVendorContact = new AssetBusinessContact();
          }
        });
    } else {
      this.existingVendorContact = new AssetBusinessContact();
    }
  }

  private initializeAcquisition(): void {
    if (!this.medicalEquipmentService.selectedEquipment.acquisitionInformation) {
      this.medicalEquipmentService.selectedEquipment.acquisitionInformation = new AssetAcquisitionInformation();
    }
    if (!this.medicalEquipmentService.selectedEquipment.acquisitionInformation.warranty) {
      this.medicalEquipmentService.selectedEquipment.acquisitionInformation.warranty = new AssetWarranty();
    }
    this.getExistingContact();
    this.loadActualCosts();
  }

  public loadActualCosts(): void {
    this.isAssetCostLoading = true;

    this.medicalEquipmentApiService.getMEAssetCostSummaryByAssetId(this.medicalEquipmentService.selectedEquipment.id).subscribe(assetCostSummary => {
      if (assetCostSummary) {
        this.assetCostSummary = assetCostSummary;
      }
      this.isAssetCostLoading = false;
    });
  }

  private loadBusinessContacts(): void {
    this.isBusinessOptionsLoading = true;
    this.medicalEquipmentApiService.getMEBusinessContactRefs(true).pipe(
      tap(() => this.isBusinessOptionsLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(businessContacts => {
      this.businessOptions = this.utilService.sortByName(businessContacts, 'name');
    });
  }

  private loadPersonnel(businessContactRef: BusinessContactRef): void {
    if (businessContactRef) {
      this.isPersonnelLoading = true;
      this.medicalEquipmentApiService.getMEAssetContactByBusinessContactId(businessContactRef.id).pipe(
        tap(() => this.isPersonnelLoading = false),
        takeUntil(this.destroy$)
      ).subscribe(businessContact => {
        this.selectedVendorContact = businessContact;
        this.businessContactOptions = this.utilService.sortByName(businessContact.contacts, 'lastName').map((contact: Contact) => {
          return {
            ...contact,
            text: this.formatDropdownDisplayText(contact),
            value: contact.contactId
          };
        });
      });
    } else {
      this.selectedVendorContact = new AssetBusinessContact();
      this.businessContactOptions = [];
    }
  }
}
