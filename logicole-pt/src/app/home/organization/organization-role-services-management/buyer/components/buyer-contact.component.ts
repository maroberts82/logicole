import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {BuyerService} from '../services/buyer.service';
import {Buyer} from '@lc-buyer-models';
import {Contact} from '@lc-app-models';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'buyer-contact',
  templateUrl: 'buyer-contact.component.html'
})
export class BuyerContactComponent implements OnInit, OnDestroy {

  public isRequired: boolean = true;
  public isReadOnly: boolean = false;
  private defaultMaxChar: number = 120;
  public charLimit: number;
  public isEmailValid: boolean = true;
  public buyerCopy: Buyer;
  public collapseContact: boolean = true;
  public collapsed: boolean = false;
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  public titleOptions = [
    'Dr',
    'Miss',
    'Mr',
    'Mrs',
    'Ms',
    'Mx'
  ];

  @ViewChild('contactForm') public contactForm: NgForm;

  constructor(private logger: LoggerService, public buyerService: BuyerService, private notificationService: NotificationService, private utilService: UtilService) { }

  public ngOnInit() {
    if (this.charLimit == null){
      this.charLimit = this.defaultMaxChar;
    }
    if (this.buyerService.currentBuyer.id !== undefined && this.buyerService.currentBuyer.id !== '') {
      this.initEditVariables();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToContactEditMode() {
    this.buyerCopy = new Buyer(this.buyerService.currentBuyer);
    this.initEditVariables();
    this.buyerService.contactSectionEditable = true;
  }

  public saveContactSection() {
    if (this.isFormValid(this.contactForm)) {
      for (let i = 0; i < this.buyerService.currentBuyer.Contact.length; i++) {
        this.buyerService.setWorkPhone(this.buyerService.currentBuyer.Contact[i], this.buyerService.currentBuyer.Contact[i].selectedWorkPhone);
        this.buyerService.setMobilePhone(this.buyerService.currentBuyer.Contact[i], this.buyerService.currentBuyer.Contact[i].selectedMobilePhone);
        this.buyerService.currentBuyer.Contact[i].selectedWorkPhone = null;
        this.buyerService.currentBuyer.Contact[i].selectedMobilePhone = null;
      }
      this.buyerService.saveContacts(this.destroy$);
    }
  }

  public cancelContactEdit() {
    // restore previous values
    this.buyerService.currentBuyer.Contact = [];
    for (let i: number = 0; i < this.buyerCopy.Contact.length; i++) {
      const newContact = new Contact();
      newContact.isDefault = this.buyerCopy.Contact[i].isDefault;
      newContact.firstName = this.buyerCopy.Contact[i].firstName;
      newContact.lastName = this.buyerCopy.Contact[i].lastName;
      newContact.title = this.buyerCopy.Contact[i].title;
      newContact.dutyTitle = this.buyerCopy.Contact[i].dutyTitle;
      newContact.email = this.buyerCopy.Contact[i].email;
      newContact.phoneNumbers = this.buyerService.copyPhoneNumbers(this.buyerCopy.Contact[i].phoneNumbers);
      newContact.selectedWorkPhone = null;
      newContact.selectedMobilePhone = null;
      this.buyerService.currentBuyer.Contact.push(newContact);
    }

    this.buyerService.contactSectionEditable = false;
  }

  private initEditVariables() {
    for (let i = 0; i < this.buyerService.currentBuyer.Contact.length; i++) {
      this.buyerService.currentBuyer.Contact[i].selectedWorkPhone = this.buyerService.getWorkPhone(this.buyerService.currentBuyer.Contact[i]);
      this.buyerService.currentBuyer.Contact[i].selectedMobilePhone = this.buyerService.getMobilePhone(this.buyerService.currentBuyer.Contact[i]);
    }
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }
}
