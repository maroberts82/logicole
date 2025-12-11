import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {PermissionService} from '../../../../../services/permission.service';
import {ProjectService} from '../../../services/project.service';
import {EMPTY, Subject} from 'rxjs';
import {BusinessContactRef} from '../../../../utilities/business-contacts/models/business-contact-ref.model';
import {switchMap, takeUntil, tap} from 'rxjs/operators';
import {UtilService} from '../../../../../services/util.service';
import {ProjectBusinessContact} from '../../models/project-business-contact';
import {Contact, PhoneNumber} from '@lc-app-models';
import {Address} from '../../../../asset/classification/manufacturer/models/address.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {Project} from '../../models/project.model';

interface ContactsToEdit {
  selectedContact: Contact;
  address: Address;
  businessContactRef: BusinessContactRef;
  businessContactOptions: Contact[];
  isMarkedForDelete: boolean;
  isNewRecord: boolean;
  isBusinessContactDeleted: boolean;
  dropdownContact: any;
}

@Component({
  selector: 'lc-project-contacts',
  templateUrl: './project-contacts.component.html'
})

export class ProjectContactsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @Input() public newProject: boolean = false;

  @ViewChild('projectContactAddForm') public projectContactAddForm: NgForm;

  public collapsed: boolean = false;
  public showAddProjectContactForm = false;
  public hasEditContactsPermission: boolean = false;
  public existingContacts: ProjectBusinessContact[] = [];
  public contactsToEdit: ContactsToEdit[] = [];
  public isBusinessOptionsLoading: boolean;
  public businessOptions: BusinessContactRef[];
  public isPersonnelLoading: boolean;
  public editingContacts: boolean = false;


  private projectUpdated$: Subject<boolean> = new Subject<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private permissionService: PermissionService,
              public notificationService: NotificationService,
              private utilService: UtilService,
              public projectService: ProjectService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.projectUpdated$.next(true);
    }
  }

  public ngOnInit() {
    this.hasEditContactsPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_CONTACTS_UPDATE);
    this.populateContacts();
    this.projectUpdated$.next(true);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingContacts = value;
    this.projectService.editingChanged$.next(value);
  }

  public cancelEditProjectContacts() {
    this.setEditing(false);
    this.showAddProjectContactForm = false;
    this.contactsToEdit = [];
  }

  public addProjectContact() {
    this.contactsToEdit.splice(0, 0, {
      address: new Address(),
      businessContactOptions: [],
      businessContactRef: new BusinessContactRef(),
      isMarkedForDelete: false,
      isNewRecord: true,
      selectedContact: new Contact(),
      isBusinessContactDeleted: false,
      dropdownContact: [],
    });

    this.contactsToEdit = this.utilService.deepCopy(this.contactsToEdit);
  }

  public removeProjectContact(i: number) {
    this.contactsToEdit.splice(i, 1);
    this.contactsToEdit = this.utilService.deepCopy(this.contactsToEdit);
  }

  public deleteProjectContact(i: number) {
    this.contactsToEdit[i].isMarkedForDelete = true;
  }

  public undoDeleteProjectContact(i: number) {
    this.contactsToEdit[i].isMarkedForDelete = false;
  }

  public saveProjectContacts(successMsg: string) {
    if (this.isValid()) {
      const contactIdListToSave: ProjectBusinessContact[] = [];

      this.contactsToEdit.filter(contact => !contact.isMarkedForDelete).forEach(contact => {
        // check for duplicate contacts and only push unique contacts
        // check for duplicate contacts and only push unique contacts
        if (contactIdListToSave.filter(contactList => contactList.businessContactRef.id === contact.businessContactRef.id
          && contactList.contact.contactId === contact.selectedContact.contactId).length === 0) {
          const projectBusinessContact = new ProjectBusinessContact;
          if (!this.utilService.isNullOrEmpty(contact.selectedContact)) {
            projectBusinessContact.contact = contact.selectedContact;
          }
          projectBusinessContact.businessContactRef = contact.businessContactRef;
          projectBusinessContact.address = contact.address;
          projectBusinessContact.isBusinessContactDeleted = contact.isBusinessContactDeleted;
          contactIdListToSave.push(projectBusinessContact);
        }
      });

      this.project.businessContactList = contactIdListToSave;

      this.projectService.saveProjectContacts(this.project.businessContactList, this.project.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.existingContacts = result;
          this.setEditing(false);
          this.showAddProjectContactForm = false;
          this.contactsToEdit = [];
          this.notificationService.successMsg(successMsg);
        }, (error => {
          this.notificationService.errorMsg(error.text);
        }));
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectContactAddForm));
    }
  }

  public editProjectContacts() {
    // Need to flatten out the contacts to make them easier to work with when editing.
    this.existingContacts.forEach(businessContact => {

      const businessContactOptions: Contact[] = [];

      const i: number = this.contactsToEdit.push({
        businessContactRef: this.utilService.deepCopy(businessContact.businessContactRef),
        address: this.utilService.deepCopy(businessContact.address),
        businessContactOptions: this.utilService.deepCopy(businessContactOptions),
        isMarkedForDelete: false,
        isNewRecord: false,
        isBusinessContactDeleted: businessContact.isBusinessContactDeleted,
        selectedContact: (businessContact.contact ? this.utilService.deepCopy(businessContact.contact) : new Contact()),
        dropdownContact: (businessContact.contact ? {
          ...businessContact.contact,
          text: this.formatDropdownDisplayText(businessContact.contact),
          value: businessContact.contact.contactId
        } : [])
      });

      this.loadPersonnel(businessContact.businessContactRef, i - 1);

    });
    this.loadBusinessContacts();
    this.setEditing(true);

    // if there are no contacts, might as well open the form with a "New" contact ready to go.
    if (this.contactsToEdit.length === 0) {
      this.addProjectContact();
    }

  }

  public populateContacts() {
    this.projectUpdated$
      .pipe(
        switchMap(() => {
          this.existingContacts = [];
          if (!this.utilService.isNullOrEmpty(this.project.businessContactList)) {
            if (this.project.businessContactList.length > 0) {
              return this.projectService.getProjectContactsByIds(this.project.businessContactList);
            }
          }
          return EMPTY;
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(projectContacts => {
        this.existingContacts = this.utilService.sortByName(projectContacts.map(projectContact => {
          return {
            ...projectContact,
            businessName: projectContact.businessContactRef.name
          };
        }), 'businessName');
      });
  }

  public loadBusinessContacts(): void {
    this.isBusinessOptionsLoading = true;
    this.projectService.getBusinessContactRefs(true).pipe(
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
      this.projectService.getProjectContactByBusinessContactId(businessContactRef.id).pipe(
        tap(() => this.isPersonnelLoading = false),
        takeUntil(this.destroy$)
      ).subscribe(businessContact => {
        this.contactsToEdit[i].address = businessContact.address;
        this.contactsToEdit[i].businessContactOptions =
          this.utilService.sortByName(businessContact.contacts.filter(contact => !contact.isDeleted && (contact?.lastName || '') !== ''), 'lastName')
            .map((contact: Contact) => {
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
    let hasDuplicate: boolean = false;
    if (this.utilService.isNullOrUndefined(this.contactsToEdit[i].dropdownContact)) {
      this.contactsToEdit[i].selectedContact = new Contact();
    } else {
      this.contactsToEdit.filter(contact => !contact.isMarkedForDelete).forEach(contact => {
        if (!hasDuplicate) {
          if (contact.selectedContact.contactId === selectedContact.contactId) {
            hasDuplicate = true;
          }
        }
      });

      if (hasDuplicate) {
        this.notificationService.warningMsg('You have specified duplicate contacts. Only one instance of the contact will be saved.');
      }

      this.contactsToEdit[i].selectedContact = new Contact(this.utilService.deepCopy(selectedContact));
    }

  }

  private formatDropdownDisplayText(contact: Contact): string {
    let returnValue: string = '';
    returnValue += this.formatLastNameFirst(contact.firstName, contact.lastName);
    if (!this.utilService.isNullOrEmpty(contact.dutyTitle)) {
      returnValue += (' - ' + contact.dutyTitle);
    }
    if (contact.isDeleted) {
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
    if (!this.utilService.isNullOrEmpty(phones)) {
      phones
        .filter(phone => !this.utilService.isNullOrEmpty(phone.value))
        .forEach(phone => {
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

  public isValid() {
    return this.projectContactAddForm.valid;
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
}
