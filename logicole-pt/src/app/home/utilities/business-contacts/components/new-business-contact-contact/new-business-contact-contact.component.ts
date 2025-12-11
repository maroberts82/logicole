import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {Contact, PhoneNumber} from '@lc-app-models';

@Component({
  selector: 'new-business-contact-contact',
  templateUrl: './new-business-contact-contact.component.html',
  styles: []
})
export class NewBusinessContactContactComponent implements OnInit, OnDestroy {
  @Input() public index: number;
  @Output() public saveBusinessContactContactClicked: EventEmitter<string> = new EventEmitter();
  @ViewChild('contactForm') public contactForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public newPhoneNumber: PhoneNumber;

  constructor(public businessContactsService: BusinessContactsService) { }

  public ngOnInit() {
    this.newPhoneNumber = new PhoneNumber();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onPrimaryContactSelect(contact: Contact): void {
    this.businessContactsService.contactEdit.contacts.forEach(c => c.isPrimary = false);
    contact.isPrimary = true;
  }

  public removeContact(index: number): void {
    this.businessContactsService.contactEdit.contacts.splice(index, 1);
  }

  public isContactFormValid(): boolean {
    return this.contactForm.valid;
  }

  public isContactFormDirty(): boolean {
    if (this.contactForm) {
      return this.contactForm.dirty;
    } else {
      return false;
    }
  }

  public addPhoneNumber(phoneType: string) {
    const newPhoneNumber = new PhoneNumber();
     newPhoneNumber.phoneNumberType = phoneType;
    this.businessContactsService.contactEdit.contacts[this.index].phoneNumbers.push(newPhoneNumber);
  }

  public removePhoneNumber(phoneNumber: PhoneNumber) {
    const index = this.businessContactsService.contactEdit.contacts[this.index].phoneNumbers.indexOf(phoneNumber);
    this.businessContactsService.contactEdit.contacts[this.index].phoneNumbers.splice(index, 1);
  }
}
