import {Component, OnDestroy, OnInit} from '@angular/core';
import {takeUntil, tap} from 'rxjs/operators';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {Subject} from 'rxjs';
import {BusinessContactRef} from '../../../../../../utilities/business-contacts/models/business-contact-ref.model';
import {Contact} from '@lc-app-models';

@Component({
  selector: 'equipment-record-bulk-update-warranty-vendor-contact',
  templateUrl: './warranty-vendor-contact.component.html',
  styles: []
})
export class WarrantyVendorContactComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isBusinessOptionsLoading: boolean = false;
  public isContactsLoading: boolean = false;
  public businessOptions: Array<BusinessContactRef> = [];
  public businessContactsOptions: Array<Contact> = [];

  constructor(private utilService: UtilService,
              private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.loadVendors();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadVendors(): void {
    this.isBusinessOptionsLoading = true;
    this.assetService.getBusinessContactRefs(true).pipe(
      tap(_ => this.isBusinessOptionsLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(businessContacts => {
      this.businessOptions = this.utilService.sortByName(businessContacts, 'name');
    });
  }

  public loadContacts(vendorId: string): void {
    this.isContactsLoading = true;
    this.assetService.getAssetContactByBusinessContactId(vendorId).pipe(
      tap(_ => this.isContactsLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(contact => {
      this.businessContactsOptions = this.utilService.sortByName(contact.contacts, 'lastName').map((contact: Contact) => {
        return {
          ...contact,
          text: this.assetService.formatContactDropdownDisplayText(contact),
          value: contact.contactId
        };
      });
    });
  }

  public onVendorChange(event): void {
    this.assetManagementBulkUpdateService.warrantyContactUpdatedValue = null;
    this.businessContactsOptions = [];
    this.loadContacts(event.id);
  }

  public onContactChange(event): void {
    if (event) {
      const contactText = this.assetService.formatContactDropdownDisplayText(event);
      this.assetManagementBulkUpdateService.warrantyContactUpdatedValueText = contactText;
    } else {
      this.assetManagementBulkUpdateService.warrantyContactUpdatedValueText = null;
    }
  }

}
