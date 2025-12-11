import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {NgForm} from '@angular/forms';
import {Subject} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {ElementUtilitiesConstants} from '../../../constants/element-utilities.constants';

@Component({
  selector: 'business-contact-address',
  templateUrl: './business-contact-address.component.html',
  styles: []
})
export class BusinessContactAddressComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public panelAddressCollapsed: boolean = false;
  public editElement: string = ElementUtilitiesConstants.BUSINESS_CONTACT_EDIT;

  @ViewChild('editAddressForm') public editAddressForm: NgForm;

  @Output() public saveBusinessContactAddressClicked: EventEmitter<string> = new EventEmitter();

  constructor(public businessContactsService: BusinessContactsService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public editAddressInformation() {
    this.businessContactsService.initializeContactEdit();
    this.businessContactsService.editingAddress = true;
  }

  public saveAddress(): void {
    if (this.editAddressForm) { this.editAddressForm.form.markAsPristine(); }
    this.saveBusinessContactAddressClicked.emit('yes');
  }

  public cancelAddressEdit() {
    this.businessContactsService.editingAddress = false;
  }

  public isAddressFormValid(): boolean {
    return this.editAddressForm.valid;
  }

  public isAddressFormDirty(): boolean {
    if (this.editAddressForm) {
      return this.editAddressForm.dirty;
    } else {
      return false;
    }
  }

  public getAddressReadOnlyFirstLine(): string {
    let line: string = '';
    if (this.businessContactsService && this.businessContactsService.currentBusinessContact && this.businessContactsService.currentBusinessContact.address) {
      if (this.businessContactsService.currentBusinessContact.address.title) {
        line += this.businessContactsService.currentBusinessContact.address.title;
        if (this.businessContactsService.currentBusinessContact.address.line1 || this.businessContactsService.currentBusinessContact.address.line2) {
          line += ', ';
        }
      }
      if (this.businessContactsService.currentBusinessContact.address.line1) {
        line += this.businessContactsService.currentBusinessContact.address.line1;
        if (this.businessContactsService.currentBusinessContact.address.line2) {
          line += ', ';
        }
      }
      if (this.businessContactsService.currentBusinessContact.address.line2) {
        line += this.businessContactsService.currentBusinessContact.address.line2;
      }
    }
    return line;
  }

  public getAddressReadOnlySecondLine(): string {
    let line: string = '';
    if (this.businessContactsService && this.businessContactsService.currentBusinessContact && this.businessContactsService.currentBusinessContact.address) {
      if (this.businessContactsService.currentBusinessContact.address.city) {
        line += this.businessContactsService.currentBusinessContact.address.city;
        if (this.businessContactsService.currentBusinessContact.address.state ||
          this.businessContactsService.currentBusinessContact.address.zip ||
          this.businessContactsService.currentBusinessContact.address.country) {
          line += ', ';
        }
      }
      if (this.businessContactsService.currentBusinessContact.address.state) {
        line += this.businessContactsService.currentBusinessContact.address.state;
        if (this.businessContactsService.currentBusinessContact.address.zip || this.businessContactsService.currentBusinessContact.address.country) {
          line += ', ';
        }
      }
      if (this.businessContactsService.currentBusinessContact.address.zip) {
        line += this.businessContactsService.currentBusinessContact.address.zip;
        if (this.businessContactsService.currentBusinessContact.address.country) {
          line += ', ';
        }
      }
      if (this.businessContactsService.currentBusinessContact.address.country) {
        line += this.businessContactsService.currentBusinessContact.address.country;
      }
    }
    return line;
  }
}
