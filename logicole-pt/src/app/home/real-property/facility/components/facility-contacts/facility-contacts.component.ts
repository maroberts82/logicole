import {Contact, PhoneNumber} from '@lc-app-models';
import {Address} from '../../../../asset/classification/manufacturer/models/address.model';
import {BusinessContactRef} from '../../../../utilities/business-contacts/models/business-contact-ref.model';
import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {EMPTY, Subject} from 'rxjs';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {FacilityService} from '../../../services/facility.service';
import {ElementConstants} from '@lc-constants/*';
import {switchMap, takeUntil, tap} from 'rxjs/operators';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityBusinessContactDetail} from '../../../models/facility-business-contact-detail.model';
import {FacilityOrgFunctionRef} from '../../../models/facility-org-function-ref.model';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {FacilityBusinessContact} from '../../../models/facility-business-contact.model';
import {Facility} from '../../../models/facility.model';


interface ContactsToEdit {
  selectedContact: Contact;
  facilityOrgFunctionRef: FacilityOrgFunctionRef;
  address: Address;
  businessContactRef: BusinessContactRef;
  businessContactOptions: Contact[];
  isMarkedForDelete: boolean;
  isNewRecord: boolean;
  isBusinessContactDeleted: boolean;
  dropdownContact: any;
}

@Component({
  selector: 'lc-facility-contacts',
  templateUrl: './facility-contacts.component.html'
})

export class FacilityContactsComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public facility: Facility;
  @Input() public newFacility: boolean = false;

  @ViewChild('facilityContactAddForm') public facilityContactAddForm: NgForm;

  public collapsed: boolean = false;
  public editingContacts: boolean = false;

  public showAddFacilityContactForm = false;
  public hasEditContactsPermission: boolean = false;
  public existingContacts: FacilityBusinessContactDetail[] = [];
  public contactsToEdit: ContactsToEdit[] = [];
  public isBusinessOptionsLoading: boolean;
  public businessOptions: BusinessContactRef[];
  public isPersonnelLoading: boolean;
  public facilityOrgFunctionRefs: FacilityOrgFunctionRef[] = [];
  public loadingFacilityOrgFunctionRefs: boolean = false;

  private facilityUpdated$: Subject<Facility> = new Subject<Facility>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private permissionService: PermissionService,
              public notificationService: NotificationService,
              private utilService: UtilService,
              public facilityApiService: FacilityApiService,
              private realPropertyLookupService: RealPropertyLookupService,
              public facilityService: FacilityService) {
  }

  public ngOnInit() {
    this.hasEditContactsPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_CONTACTS_UPDATE);
    this.loadFacilityOrgFunctionRefs();
    this.populateContacts();
    this.facilityUpdated$.next(this.facility);
   }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.facility && !changes.facility.firstChange) {
      if (!this.utilService.compareObjectsById(changes.facility.currentValue, changes.facility.previousValue)) {
        this.facilityUpdated$.next(changes.facility.currentValue);
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cancelEditFacilityContacts() {
    this.setEditing(false);
    this.showAddFacilityContactForm = false;
    this.contactsToEdit = [];
  }

  public addFacilityContact() {
    this.contactsToEdit.splice(0, 0, {
      address: new Address(),
      businessContactOptions: [],
      businessContactRef: new BusinessContactRef(),
      isMarkedForDelete: false,
      isNewRecord: true,
      selectedContact: new Contact(),
      facilityOrgFunctionRef: new FacilityOrgFunctionRef(),
      isBusinessContactDeleted: false,
      dropdownContact: [],
    });

    this.contactsToEdit = this.utilService.deepCopy(this.contactsToEdit);
    this.contactsToEdit[0].facilityOrgFunctionRef = null;
    this.contactsToEdit[0].businessContactRef = null;
  }

  public removeFacilityContact(i: number) {
    this.contactsToEdit.splice(i, 1);
    this.contactsToEdit = this.utilService.deepCopy(this.contactsToEdit);
  }

  public deleteFacilityContact(i: number) {
    this.contactsToEdit[i].isMarkedForDelete = true;
  }

  public undoDeleteFacilityContact(i: number) {
    this.contactsToEdit[i].isMarkedForDelete = false;
  }

  public saveFacilityContacts(successMsg: string) {
    if (this.isValid()) {
      const contactIdListToSave: FacilityBusinessContact[] = [];
      this.contactsToEdit.filter(contact => !contact.isMarkedForDelete).forEach(contact => {
          // check for duplicate contacts and only push unique contacts
          if (contactIdListToSave.filter(contactList => contactList.businessContactRef.id === contact.businessContactRef.id
          && contactList.contactId === contact.selectedContact.contactId &&
            contactList.facilityOrgFunctionRef.id === contact.facilityOrgFunctionRef.id).length === 0) {
            const facilityBusinessContact = new FacilityBusinessContact;
            if (!this.utilService.isNullOrEmpty(contact.selectedContact)){
              facilityBusinessContact.contactId = contact.selectedContact.contactId;
            }
            facilityBusinessContact.businessContactRef = contact.businessContactRef;
            facilityBusinessContact.facilityOrgFunctionRef = contact.facilityOrgFunctionRef;
            contactIdListToSave.push(facilityBusinessContact);
          } else {
            this.notificationService.warningMsg('You have specified duplicate contacts.  Only one instance of the contact will be saved');
          }

        });

      this.facility.businessContacts = contactIdListToSave;
      this.facilityService.updateFacilityContacts(this.facility.businessContacts, this.facility.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(result => {
            this.existingContacts = result;
            this.setEditing(false);
            this.showAddFacilityContactForm = false;
            this.contactsToEdit = [];
            this.notificationService.successMsg(successMsg);
          }, (error => {
            this.notificationService.errorMsg(error.text);
          }));
    } else {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.facilityContactAddForm));
    }
  }

  public editFacilityContacts() {
    this.setEditing(true);
    // Need to flatten out the contacts to make them easier to work with when editing.
    this.existingContacts.forEach(businessContact => {

        const businessContactOptions: Contact[] = [];

        const i: number = this.contactsToEdit.push({
          businessContactRef: this.utilService.deepCopy(businessContact.businessContactRef),
          facilityOrgFunctionRef: this.utilService.deepCopy(businessContact.facilityOrgFunctionRef),
          address: this.utilService.deepCopy(businessContact.address),
          businessContactOptions: this.utilService.deepCopy(businessContactOptions),
          isMarkedForDelete: false,
          isNewRecord: false,
          isBusinessContactDeleted: businessContact.isDeleted,
          selectedContact: (businessContact.contacts[0] ? this.utilService.deepCopy(businessContact.contacts[0]) : new Contact()),
          dropdownContact: (businessContact.contacts[0] ? {...businessContact.contacts[0],
            text: this.formatDropdownDisplayText(businessContact.contacts[0]),
            value: businessContact.contacts[0].contactId} : [])
         });
        this.loadPersonnel(businessContact.businessContactRef, i - 1);


    });
    this.loadBusinessContacts();
    this.setEditing(true);

    // if there are no contacts, might as well open the form with a "New" contact ready to go.
    if (this.contactsToEdit.length === 0) {
      this.addFacilityContact();
    }
  }

  public populateContacts() {
    this.facilityUpdated$
      .pipe(
        switchMap(facility => {
          if (!this.utilService.isNullOrEmpty(facility.businessContacts)) {
            if (this.facility.businessContacts.length > 0) {
              return this.facilityService.getFacilityContactsByIds(facility.businessContacts);
            }
          }
          this.existingContacts = [];
          return EMPTY;
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(facilityContacts => {
        this.existingContacts = [];
        this.existingContacts = this.utilService.sortByName(facilityContacts.map(facilityContact => {
          return {
            ...facilityContact,
            businessName: facilityContact.businessContactRef.name
          };
        }), 'businessName');
      });
  }

  public loadBusinessContacts(): void {
    this.isBusinessOptionsLoading = true;
    this.facilityService.getBusinessContactRefs(true).pipe(
      tap(() => this.isBusinessOptionsLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(businessContacts => {
      this.businessOptions = this.utilService.sortByName(businessContacts, 'name');
    });
  }

  public businessContactValueChanged(businessContactRef: BusinessContactRef, i: number): void {
    this.contactsToEdit[i].selectedContact = new Contact();
    this.contactsToEdit[i].dropdownContact = [];
    this.contactsToEdit[i].isBusinessContactDeleted = false;
    this.loadPersonnel(businessContactRef, i);
  }

  public loadPersonnel(businessContactRef: BusinessContactRef, i: number): void {
    if (businessContactRef) {
      this.isPersonnelLoading = true;
      this.facilityService.getFacilityContactByBusinessContactId(businessContactRef.id).pipe(
        tap(() => this.isPersonnelLoading = false),
        takeUntil(this.destroy$)
      ).subscribe(businessContact => {
        this.contactsToEdit[i].address = businessContact.address;
        this.contactsToEdit[i].businessContactOptions =
          this.utilService.sortByName(businessContact.contacts.filter(contact => !contact.isDeleted && contact.lastName !== ''), 'lastName').map((contact: Contact) => {
        return {
            ...contact,
            text: this.formatDropdownDisplayText(contact),
            value: contact.contactId
          };
        });
      });
    }
  }

  public setSelectedContact(selectedContact: Contact, i: number) {
      if (this.utilService.isNullOrUndefined(this.contactsToEdit[i].dropdownContact)){
        this.contactsToEdit[i].selectedContact = new Contact();
      } else {
        if (selectedContact.contactId !== '') {
          this.contactsToEdit[i].selectedContact = new Contact(this.utilService.deepCopy(selectedContact));
        } else {
          this.contactsToEdit[i].selectedContact = new Contact();
        }
      }
  }

  private formatDropdownDisplayText(contact: Contact): string {
    let returnValue: string = '';
    returnValue += this.formatLastNameFirst(contact.firstName, contact.lastName);
    if (!this.utilService.isNullOrEmpty(contact.dutyTitle)) {
      returnValue += (' - ' + contact.dutyTitle);
    }
    if (contact.isDeleted){
      returnValue += (' (DELETED) ');
    }
    return returnValue;
  }

  private formatLastNameFirst(firstName: string, lastName: string): string {
    let fullName: string = (!this.utilService.isNullOrEmpty(lastName) ? lastName : '');
    fullName += (!this.utilService.isNullOrEmpty(fullName) && !this.utilService.isNullOrEmpty(firstName) ? ', ' : '');
    fullName += (!this.utilService.isNullOrEmpty(firstName) ? firstName : '');
    return fullName;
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
    if (!this.utilService.isArrayNullOrEmpty(phones)) {
      phones.forEach(phone => {
        if (!this.utilService.isNullOrEmpty(phone.value)) {
          if (!this.utilService.isNullOrEmpty(formattedPhones)) {
            formattedPhones += '<br>';
          }
          formattedPhones += ('<span>(' + (this.utilService.isNullOrEmpty(phone.phoneNumberType) ? 'UNKNOWN' : phone.phoneNumberType) + ') ' + phone.value + '</span>');
        }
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

  public isValid() {
    return this.facilityContactAddForm.valid;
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

  private loadFacilityOrgFunctionRefs(): void {
    this.loadingFacilityOrgFunctionRefs = true;
    this.realPropertyLookupService.getFacilityOrgFunctionRefs().subscribe(refs => {
      this.facilityOrgFunctionRefs = this.utilService.sortByName(refs, 'description');
      this.loadingFacilityOrgFunctionRefs = false;
    });
  }

  private setEditing(isEditing: boolean): void {
    this.editingContacts = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
