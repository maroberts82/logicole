import {Component, EventEmitter, OnDestroy, OnInit, Output, QueryList, ViewChild, ViewChildren} from '@angular/core';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {Contact, PhoneNumber} from '@lc-app-models';
import {NewBusinessContactContactComponent} from '../new-business-contact-contact/new-business-contact-contact.component';

@Component({
  selector: 'lc-new-business-contact-contacts',
  templateUrl: './new-business-contact-contacts.component.html',
  styles: []
})
export class NewBusinessContactContactsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('contactForm') public contactForm: NgForm;

  @ViewChildren('contact')
  public contacts: QueryList<NewBusinessContactContactComponent>;

  @Output() public saveBusinessContactContactClicked: EventEmitter<string> = new EventEmitter();

  constructor(public businessContactsService: BusinessContactsService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addContact() {
    this.businessContactsService.contactEdit.contacts.push(new Contact());
  }

  public isContactsFormValid(): boolean {
    return this.contacts.toArray().every(contact => contact.contactForm.valid);
  }

  public isContactFormDirty(): boolean {
    return this.contacts.some(contact => contact.contactForm.dirty);
  }

  public addPhoneNumber(type: string) {
    const phoneNumber: PhoneNumber = new PhoneNumber();
    phoneNumber.phoneNumberType = type;
    phoneNumber.value = '';
    // this.serviceContactsService.contactEdit.contact.phoneNumbers.push(phoneNumber);
  }

  public removePhoneNumber(phoneNumber: PhoneNumber) {
    // const index = this.serviceContactsService.contactEdit.contact.phoneNumbers.indexOf(phoneNumber);
    // this.serviceContactsService.contactEdit.contact.phoneNumbers.splice(index, 1);
  }

}
