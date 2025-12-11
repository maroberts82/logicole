import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {Subject} from 'rxjs';
import {Contact, PhoneNumber} from '@lc-app-models';
import {ElementConstants} from '@lc-constants/*';
import {NotificationService} from '../../../../../services/core';
import {UtilService} from '../../../../../services/util.service';
import {ElementUtilitiesConstants} from '../../../constants/element-utilities.constants';

@Component({
  selector: 'business-contact-contact',
  templateUrl: './business-contact-contact.component.html',
  styleUrls: ['./business-contact-contact.component.scss']
})
export class BusinessContactContactComponent implements OnInit, OnDestroy {
  @Input() public contact: Contact;
  @Input() public index: number;
  @Output() public saveBusinessContactClicked: EventEmitter<string> = new EventEmitter();
  @ViewChild('contactForm') public contactForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public editElement: string = ElementUtilitiesConstants.BUSINESS_CONTACT_EDIT;

  constructor(public businessContactsService: BusinessContactsService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public editContactInformation(index: number) {
    this.businessContactsService.initializeContactEdit();
    this.businessContactsService.editingContact = true;
    this.businessContactsService.contactEdit.contacts[index].isMarkedForEdit = true;
  }


  public onPrimaryContactSelect(contact: Contact): void {
    this.businessContactsService.contactEdit.contacts.forEach(c => c.isPrimary = false);
    contact.isPrimary = true;
  }

  public onConfirmRemoveContact(index: number): void {
    this.businessContactsService.editingContact = false;
    this.businessContactsService.contactEdit.contacts[index].isDeleted = true;
    this.saveBusinessContactClicked.emit('yes');

  }

  public onRemoveContact(index: number): void {
    if (this.validateDeleteAllowed(index)) {
      this.businessContactsService.contactEdit.contacts[index].isMarkedForDelete = true;
      this.businessContactsService.editingContact = true;
    } else {
      this.businessContactsService.contactEdit.contacts[index].isMarkedForDelete = false;

    }
  }

  public onCancelRemoveContact(index: number) {
    this.businessContactsService.contactEdit.contacts[index].isMarkedForDelete = false;
    this.businessContactsService.editingContact = false;
  }

  public addPhoneNumber(type: string) {
    const phoneNumber: PhoneNumber = new PhoneNumber();
    phoneNumber.phoneNumberType = type;
    phoneNumber.value = '';
    this.businessContactsService.contactEdit.contacts[this.index].phoneNumbers.push(phoneNumber);
  }

  public removePhoneNumber(phoneNumber: PhoneNumber) {
    const index = this.businessContactsService.contactEdit.contacts[this.index].phoneNumbers.indexOf(phoneNumber);
    this.businessContactsService.contactEdit.contacts[this.index].phoneNumbers.splice(index, 1);
  }

  public saveContacts(index: number): void {
    if (this.isFormValid(this.contactForm)) {
      this.markContactsAsPristine();
      for (let i = 0; i < this.businessContactsService.contactEdit.contacts.length; i++) {
        if (this.businessContactsService.contactEdit.contacts[i].isMarkedForDelete){
          this.businessContactsService.contactEdit.contacts[i].isDeleted = true;
        } else {
          if (this.businessContactsService.contactEdit.contacts[i].isNewRecord){
            if (this.businessContactsService.contactEdit.contacts[i].lastName === '' &&
                this.businessContactsService.contactEdit.contacts[i].firstName === '' &&
                this.businessContactsService.contactEdit.contacts[i].phoneNumbers.length === 0 &&
                this.businessContactsService.contactEdit.contacts[i].division === '' &&
                this.businessContactsService.contactEdit.contacts[i].email === '' &&
                this.businessContactsService.contactEdit.contacts[i].dutyTitle === '' &&
                this.businessContactsService.contactEdit.contacts[i].title === '' &&
                this.businessContactsService.contactEdit.contacts[i].rankGrade === '' &&
                this.businessContactsService.contactEdit.contacts[i].website === '') {
                this.businessContactsService.contactEdit.contacts.splice(i, 1);
            }
          }
        }
      }

      this.saveBusinessContactClicked.emit('yes');

    }
  }

  private isFormValid(form: NgForm): boolean {
      if (form.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
        return false;
      }
      return true;
    }

  private markContactsAsPristine(): void {
      this.contactForm.form.markAsPristine();
  }

  public cancelContactEdit(index) {
    this.businessContactsService.editingContact = false;
    this.businessContactsService.contactEdit.contacts[index].isMarkedForEdit = false;

  }

  public onCancelAdd(index) {
    this.businessContactsService.contactEdit.contacts.splice(index, 1);
    this.businessContactsService.editingContact = false;
  }
  public validateDeleteAllowed(index: number): boolean {
    let isValid: boolean = false;
    if (this.businessContactsService.contactEdit.contacts[index].isQualityAssuranceEvaluator && this.businessContactsService.contactEdit.isQualityAssuranceOrganization) {
      if (this.businessContactsService.contactEdit.contacts.filter(contact => (contact.isQualityAssuranceEvaluator && !contact.isDeleted)).length > 1) {
        return true;
      }
      for (let i = 0; i < this.businessContactsService.contactEdit.services.length; i++) {
        if (this.businessContactsService.contactEdit.services[i].personnel.filter(person => person.contact.isQualityAssuranceEvaluator && !person.contact.isDeleted).length > 0) {
          isValid = true;
          break;
        }
      }
      if (!isValid){
        this.notificationService.errorMsg('Delete not allowed - A Quality Assurance Evaluator is required as the Business Contact is set to a Quality Assurance Organization.');
      }
    } else {
      if (this.businessContactsService.contactEdit.qualityControlPercent > 0 && this.businessContactsService.contactEdit.contacts[index].isQualityControlInspector) {
        if (this.businessContactsService.contactEdit.contacts.filter(contact => (contact.isQualityControlInspector && !contact.isDeleted)).length > 1) {
          return true;
        }
        for (let i = 0; i < this.businessContactsService.contactEdit.services.length; i++) {
          if (this.businessContactsService.contactEdit.services[i].personnel.filter(person => person.contact.isQualityControlInspector && !person.contact.isDeleted).length > 0) {
            isValid = true;
            break;
          }
        }
        if (!isValid){
          this.notificationService.errorMsg('Delete not allowed - A Quality Control Inspector is required to set the Quality Control Sampling.');
        }
      } else {
        isValid = true;
      }
    }
    return isValid;
  }

}
