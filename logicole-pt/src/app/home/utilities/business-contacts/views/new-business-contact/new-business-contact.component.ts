import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {BusinessPersonnelSearch} from '../../models/business-personnel-search.model';
import {LcMessageBoxComponent, LcNotesComponent} from '@lc-common-components';
import {MessageBoxConfiguration, Note} from '@lc-app-models';
import {NgForm} from '@angular/forms';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {BusinessContact} from '../../models/business-contact.model';
import {takeUntil} from 'rxjs/operators';
import {NewBusinessContactAddressComponent} from '../../components/new-business-contact-address/new-business-contact-address.component';
import {RouteConstants} from '@lc-constants/*';
import {NewBusinessContactInformationComponent} from '../../components/new-business-contact-information/new-business-contact-information.component';
import {NewBusinessContactSkillsComponent} from '../../components/new-business-contact-skills/new-business-contact-skills.component';
import {NewBusinessContactContactsComponent} from '../../components/new-business-contact-contacts/new-business-contact-contacts.component';
import {RouteUtilitiesConstants} from '../../../constants/route-utilities.constants.ts';

@Component({
  selector: 'lc-new-business-contact',
  templateUrl: './new-business-contact.component.html'
})
export class NewBusinessContactComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loadingNewService: boolean = false;
  public businessContactsData: BusinessPersonnelSearch[] = [];

  @ViewChild('confirmExitUnsavedBusinessContactBox', {static: true}) public confirmExitUnsavedBusinessContactBox: LcMessageBoxComponent;
  public confirmExitUnsavedBusinessContactConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    useAnimation: false,
    allowEscapeToClose: false,
    showBackdrop: true,
    allowBackdropClickToClose: false,
    showLargeModal: false,
    icon: null,
    parentCloseModal: false
  };

  @ViewChild('editServicesForm') public editServicesForm: NgForm;
  @ViewChild('detailInformationComponent')
  public newBusinessContactInformationComponent: NewBusinessContactInformationComponent;
  @ViewChild('detailAddressComponent')
  public newBusinessContactAddressComponent: NewBusinessContactAddressComponent;
  @ViewChild('detailContactsComponent')
  public newBusinessContactContactsComponent: NewBusinessContactContactsComponent;
  @ViewChild('detailSkillsComponent')
  public newBusinessContactSkillsComponent: NewBusinessContactSkillsComponent;


  @ViewChild('detailsTabLink') public detailsTabLink: ElementRef;
  @ViewChild('shopsTabLink') public shopsTabLink: ElementRef;
  @ViewChild('notesTabLink') public notesTabLink: ElementRef;
  @ViewChild('notesComponent')
  public notesComponent: LcNotesComponent;
  public isTabDisabled: boolean = true;

  constructor(private navigationService: StateNavigationService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              public businessContactsService: BusinessContactsService) {
  }

  public ngOnInit() {
    this.businessContactsService.setActiveTabToDetails();
    this.businessContactsService.editAllowed = true;
    this.businessContactsService.getAllSkills();
    this.businessContactsService.contactEdit = new BusinessContact();
    this.businessContactsService.currentBusinessContact.managedByNodeRef = this.businessContactsService.contactEdit.managedByNodeRef;
    this.businessContactsService.canEditActiveFlag = this.isBusinessContactActive();
    this.businessContactsService.preSelectionIds = [];
    this.businessContactsService.selectedTypeOptions = [];
    this.businessContactsService.newContactJustSaved = false;
    this.businessContactsService.updateQualityRules();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public isBusinessContactActive() {
    return this.businessContactsService.currentBusinessContact.isActive;
  }

  public confirmExitUnsavedBusinessContact(action: string) {
    if (action === 'Yes') {
      this.businessContactsService.contactEdit = new BusinessContact();
      this.navigationService.back();
    }
  }

  public isBusinessContactFormDirty(): boolean {
    return (this.newBusinessContactInformationComponent != null && this.newBusinessContactInformationComponent.isInformationFormDirty())
      || (this.newBusinessContactContactsComponent != null && this.newBusinessContactContactsComponent.isContactFormDirty())
      || (this.newBusinessContactSkillsComponent != null && this.newBusinessContactSkillsComponent.isServicesFormDirty())
      || (this.newBusinessContactAddressComponent != null && this.newBusinessContactAddressComponent.isAddressFormDirty());
  }

  private isBusinessContactFormValid(): boolean {
    const forms: Array<NgForm> = [];
    forms.push(this.newBusinessContactInformationComponent.identificationForm);
    this.newBusinessContactContactsComponent.contacts.forEach(contact => forms.push(contact.contactForm));
    this.newBusinessContactSkillsComponent.skills.forEach(skill => forms.push(skill.servicesForm));
    return (this.allFormsValid(forms) && this.businessContactsService.typesSelectedValid());
  }

  public isBusinessContactMainFormValid(): boolean {
    return (this.newBusinessContactInformationComponent != null && this.newBusinessContactInformationComponent.isInformationFormValid())
      && (this.newBusinessContactContactsComponent != null && this.newBusinessContactContactsComponent.isContactsFormValid())
      && (this.newBusinessContactAddressComponent != null && this.newBusinessContactAddressComponent.isAddressFormValid());
  }

  public goBack(): void {
    if (this.isBusinessContactFormDirty()) {
      this.confirmExitUnsavedBusinessContactBox.showDialog();
    } else {
      this.businessContactsService.contactEdit = new BusinessContact();
      this.navigationService.back();
    }
  }

  public saveAddress(): void {
    this.saveBusinessContactAddress();
    this.businessContactsService.editingAddress = false;
  }

  public saveContact(): void {
    this.saveBusinessContactContact();
    this.businessContactsService.editingContact = false;
  }

  public saveIdentification(): void {
    this.saveBusinessContactInformation();
    this.businessContactsService.editingIdentification = false;
  }

  public saveServices(): void {
    let errorFound: boolean = false;
    for (const service of this.businessContactsService.contactEdit.services) {
      if (!errorFound && service.personnel != null) {
        for (let i = 0; i < service.personnel.length; i++) {
          const firstName: string = service.personnel[i].contact.firstName;
          const lastName: string = service.personnel[i].contact.lastName;
          const email: string = service.personnel[i].contact.email;
          if ((i + 1) < service.personnel.length && !errorFound) {
            for (let j = i + 1; j < service.personnel.length; j++) {
              if (firstName.toUpperCase() === service.personnel[j].contact.firstName.toUpperCase() &&
                lastName.toUpperCase() === service.personnel[j].contact.lastName.toUpperCase() &&
                email.toUpperCase() === service.personnel[j].contact.email.toUpperCase()) {
                this.notificationService.errorMsg(firstName + ' ' + lastName + ', with Email ' + email + ', is already defined.');
                errorFound = true;
                break;
              }
            }
          }
        }
      }
    }
    if (!errorFound) {
      this.saveBusinessContactSkills();
      this.businessContactsService.editingServices = false;
    }
  }

  public saveBusinessContact(): void {
    if (this.isBusinessContactFormValid()) {
      if (this.newBusinessContactSkillsComponent) {
        this.newBusinessContactSkillsComponent.saveNewSkills();
      }
      for (let i = 0; i < this.businessContactsService.contactEdit.contacts.length; i++) {
        if (this.businessContactsService.contactEdit.contacts[i].lastName === '' &&
            this.businessContactsService.contactEdit.contacts[i].firstName === '' &&
            this.businessContactsService.contactEdit.contacts[i].phoneNumbers.length === 0 &&
            this.businessContactsService.contactEdit.contacts[i].division === '' &&
            this.businessContactsService.contactEdit.contacts[i].email === '' &&
            this.businessContactsService.contactEdit.contacts[i].dutyTitle === '' &&
            this.businessContactsService.contactEdit.contacts[i].title === '' &&
            this.businessContactsService.contactEdit.contacts[i].rankGrade === '' &&
            this.businessContactsService.contactEdit.contacts[i].website === ''){
          this.businessContactsService.contactEdit.contacts.splice(i, 1);
        }
      }
      this.businessContactsService.saveBusinessContact().pipe(takeUntil(this.destroy$)).subscribe(contact => {
        this.applySavedBusinessContact(contact);
        this.businessContactsService.newContactJustSaved = true;
      });
    }

  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  private allFormsValid(forms: Array<NgForm>): boolean {
    return forms.every(form => this.isFormValid(form));
  }

  public saveBusinessContactInformation(): void {
    this.businessContactsService.saveBusinessContactInformation().pipe(takeUntil(this.destroy$)).subscribe(contact => {
      this.applySavedBusinessContact(contact);
    });
  }

  public saveBusinessContactContact(): void {
    this.businessContactsService.saveBusinessContactContact().pipe(takeUntil(this.destroy$)).subscribe(contact => {
      this.applySavedBusinessContact(contact);
    });
  }

  public saveBusinessContactAddress(): void {
    this.businessContactsService.saveBusinessContactAddress().pipe(takeUntil(this.destroy$)).subscribe(contact => {
      this.applySavedBusinessContact(contact);
    });
  }

  public saveBusinessContactSkills(): void {
    this.businessContactsService.saveBusinessContactSkills().pipe(takeUntil(this.destroy$)).subscribe(contact => {
      this.applySavedBusinessContact(contact);
    });
  }

  private applySavedBusinessContact(contact: BusinessContact): void {
    this.businessContactsService.currentBusinessContact = contact;
    this.businessContactsService.currentBusinessContact.contacts = this.utilService.sortByName(this.businessContactsService.currentBusinessContact.contacts, 'lastName');
    this.businessContactsService.contactEdit = this.businessContactsService.currentBusinessContact;
    this.notificationService.successMsg('Business Contact ' + this.businessContactsService.currentBusinessContact.name + ' has been saved');
    if (this.editServicesForm) {
      this.editServicesForm.form.markAsPristine();
    }
    this.businessContactsService.refreshBusinessContactList$.next(true);
    this.businessContactsService.newBusinessContact = false;
    this.businessContactsService.canEditActiveFlag = this.isBusinessContactActive();
    this.businessContactsService.currentBusinessContact.notes = contact.notes;
    // remain on the same tab you Saved from
    if (this.businessContactsService.tabControl.shopsTabActive === true) {
      this.shopsTabLink.nativeElement.click();
    } else if (this.businessContactsService.tabControl.notesTabActive === true) {
      this.notesTabLink.nativeElement.click();
    } else {
      this.detailsTabLink.nativeElement.click();
    }
    this.navigationService.navigateTo(RouteUtilitiesConstants.BUSINESS_CONTACT_DETAILS);
  }

  public setActiveTabToDetails() {
    this.businessContactsService.setActiveTabToDetails();
  }

  public setActiveTabToSkills(): void {
    this.isTabDisabled = !this.isBusinessContactMainFormValid();
    if (!this.isTabDisabled) {
      this.loadBusinessContacts();
      this.subscribeToBusinessContactsAfterUpdate();
      this.businessContactsService.setActiveTabToShops();
    }
  }

  public setActiveTabToNotes(): void {
    this.isTabDisabled = !this.isBusinessContactMainFormValid();
    if (!this.isTabDisabled) {
      this.loadBusinessContacts();
      this.subscribeToBusinessContactsAfterUpdate();
      this.businessContactsService.setActiveTabToNotes();
    }
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public subscribeToBusinessContactsAfterUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.businessContactsService.refreshBusinessContactList$,
      this.populateBusinessContacts.bind(this));
  }

  public loadBusinessContacts() {
    if ( this.businessContactsService.skillBeingEdited === null || !this.businessContactsService.isSkillBeingEdited(this.businessContactsService.skillBeingEdited) ) {
      this.populateBusinessContacts();
    }
  }

  private populateBusinessContacts(): void {
    this.businessContactsService.loadBusinessContactsList = true;
    const businessContactSearchList: BusinessPersonnelSearch[] = [];
    this.businessContactsService.contactEdit.services.forEach(service => {
      this.loadingNewService = true;
      if (service.personnel.length === 0) {
        const person: BusinessPersonnelSearch = new BusinessPersonnelSearch();
        person.skill = service.skillRef.name;
        person.defaultLaborRate = service.defaultLaborRate;
        businessContactSearchList.push(person);
      } else {
        service.personnel.forEach(personnel => {
          const person: BusinessPersonnelSearch = new BusinessPersonnelSearch();
          if (this.loadingNewService) {
            this.loadingNewService = false;
          }
          person.skill = service.skillRef.name;
          person.defaultLaborRate = service.defaultLaborRate;
          person.firstName = personnel.contact.firstName;
          person.lastName = personnel.contact.lastName;
          person.personnelId = personnel.personnelId;
          person.title = personnel.contact.title;
          person.rankGrade = personnel.contact.rankGrade;
          person.dutyTitle = personnel.contact.dutyTitle;
          person.laborRate = personnel.laborRate;
          if (personnel.address !== undefined && personnel.address) {
            person.address = personnel.address.line1 + ' ' + personnel.address.line2 + ' ' +
              personnel.address.city + ', ' + personnel.address.state + ' ' + personnel.address.zip;
            person.addressTitle = personnel.address.title;
            person.addressLine1 = personnel.address.line1;
            person.addressLine2 = personnel.address.line2;
            person.city = personnel.address.city;
            person.state = personnel.address.state;
            person.zip = personnel.address.zip;
            person.country = personnel.address.country;
            person.phoneNumbers = personnel.contact.phoneNumbers;
          }
          businessContactSearchList.push(person);
        });
      }
    });
    if (businessContactSearchList !== null && businessContactSearchList.length > 0) {
      this.businessContactsData = businessContactSearchList;
      this.newBusinessContactSkillsComponent.businessContactsDataWrapper.populateDataList(this.businessContactsData, true);
      this.businessContactsService.loadBusinessContactsList = true;
    }
  }

  public saveNote(noteToSave: Note): void {
    if (this.businessContactsService.newBusinessContact) {
      this.businessContactsService.contactEdit.notes.push(noteToSave);
      this.notesComponent.updateNotes(this.businessContactsService.contactEdit.notes);
    } else {
      this.businessContactsService.saveNote(noteToSave).pipe(
        takeUntil(this.destroy$)
      ).subscribe((contact) => {
        this.applySavedBusinessContact(contact);
      });
    }
  }

  public removeNote(noteToRemove: Note): void {
    if (this.businessContactsService.newBusinessContact) {
      const index = this.businessContactsService.contactEdit.notes.indexOf(noteToRemove);
      this.businessContactsService.contactEdit.notes.splice(index, 1);
      this.notesComponent.updateNotes(this.businessContactsService.contactEdit.notes);
    } else {
      this.businessContactsService.removeNote(noteToRemove).pipe(
        takeUntil(this.destroy$)
      ).subscribe((contact) => {
        this.applySavedBusinessContact(contact);
      });
    }
  }

}
