import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, QueryList, ViewChild, ViewChildren} from '@angular/core';
import {Contact} from '@lc-app-models';
import {Subject} from 'rxjs';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {NotificationService} from '../../../../../services/core';
import {UtilService} from '../../../../../services/util.service';
import {BusinessContactContactComponent} from '../business-contact-contact/business-contact-contact.component';
import {ElementConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {ElementUtilitiesConstants} from '../../../constants/element-utilities.constants';

@Component({
  selector: 'business-contact-contacts',
  templateUrl: './business-contact-contacts.component.html',
  styles: []
})
export class BusinessContactContactsComponent implements OnInit, OnDestroy {
  @Input() public contact: Contact;
  @Output() public saveBusinessContactContactsClicked: EventEmitter<string> = new EventEmitter();
  @ViewChildren('contact')
  @ViewChild('contactForm') public contactForm: NgForm;

  public contacts: QueryList<BusinessContactContactComponent>;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public panelContactCollapsed: boolean = false;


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

  public saveContacts(index: number): void {

      this.saveBusinessContactContactsClicked.emit('yes');

  }

  public removeContact(index: number): void {
    this.businessContactsService.contactEdit.contacts.splice(index, 1);
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  public addContact() {
    const newContact = new Contact();
    newContact.isNewRecord = true;
    newContact.isMarkedForEdit = true;
    newContact.isMarkedForDelete = false;
    newContact.isPrimary = false;
    this.businessContactsService.contactEdit.contacts.push(newContact);
    this.businessContactsService.editingContact = true;
  }

  private markContactsAsPristine(): void {
     this.contactForm.form.markAsPristine();
   }

  public cancelContactEdit() {
    this.businessContactsService.editingContact = false;
  }

  public isContactsFormDirty(): boolean {
    if (this.contactForm) {
      return this.contactForm.dirty;
    } else {
      return false;
    }
  }

}
