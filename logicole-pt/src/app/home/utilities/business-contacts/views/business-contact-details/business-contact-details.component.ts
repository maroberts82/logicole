import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {BusinessContact} from '../../models/business-contact.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {LcMessageBoxComponent, LcNotesComponent} from '@lc-common-components';
import {MessageBoxConfiguration, Note} from '@lc-app-models';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {BusinessPersonnelSearch} from '../../models/business-personnel-search.model';
import {UtilService} from '../../../../../services/util.service';
import {BusinessContactInformationComponent} from '../../components/business-contact-information/business-contact-information.component';
import {BusinessContactAddressComponent} from '../../components/business-contact-address/business-contact-address.component';
import {BusinessContactSkillsComponent} from '../../components/business-contact-skills/business-contact-skills.component';
import {BusinessContactContactsComponent} from '../../components/business-contact-contacts/business-contact-contacts.component';
import {PermissionService} from '../../../../../services/permission.service';
import {RouteUtilitiesConstants} from '../../../constants/route-utilities.constants.ts';
import {ElementUtilitiesConstants} from '../../../constants/element-utilities.constants';

@Component({
  selector: 'lc-business-contact-details',
  templateUrl: './business-contact-details.component.html',
  styles: []
})
export class BusinessContactDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loadingNewService: boolean = false;
  public businessContactsData: BusinessPersonnelSearch[] = [];
  public deleteElement: string = ElementUtilitiesConstants.BUSINESS_CONTACT_DELETE;
  public editElement: string = ElementUtilitiesConstants.BUSINESS_CONTACT_EDIT;
  public canAddNewNotes: boolean;

  @ViewChild('confirmBusinessContactIsDeletedBox', {static: true}) public confirmBusinessContactIsDeletedBox: LcMessageBoxComponent;
  public confirmBusinessContactIsDeletedBoxConfig: MessageBoxConfiguration = {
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
  public businessContactInformationComponent: BusinessContactInformationComponent;
  @ViewChild('detailAddressComponent')
  public businessContactAddressComponent: BusinessContactAddressComponent;
  @ViewChild('detailContactsComponent')
  public businessContactContactsComponent: BusinessContactContactsComponent;
  @ViewChild('detailSkillsComponent')
  public businessContactSkillsComponent: BusinessContactSkillsComponent;

  @ViewChild('detailsTabLink') public detailsTabLink: ElementRef;
  @ViewChild('servicesTabLink') public servicesTabLink: ElementRef;
  @ViewChild('notesTabLink') public notesTabLink: ElementRef;
  @ViewChild('notesComponent')
  public notesComponent: LcNotesComponent;

  constructor(private navigationService: StateNavigationService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public businessContactsService: BusinessContactsService) {
  }

  public ngOnInit() {
    this.businessContactsService.setActiveTabToDetails();
    this.businessContactsService.getAllSkills();
    this.businessContactsService.currentBusinessContact.contacts = this.utilService.sortByName(this.businessContactsService.currentBusinessContact.contacts, 'lastName');
    this.businessContactsService.currentBusinessContact.contacts = this.utilService.sortResults(this.businessContactsService.currentBusinessContact.contacts, 'isPrimary', false);
    this.businessContactsService.contactEdit = new BusinessContact(this.businessContactsService.currentBusinessContact);
    this.businessContactsService.canEditActiveFlag = this.isBusinessContactActive();
    this.businessContactsService.editingIdentification = false;
    this.businessContactsService.editingAccess = false;
    this.businessContactsService.editingContact = false;
    this.businessContactsService.editingAddress = false;
    this.businessContactsService.editingServices = false;
    this.businessContactsService.canShopsTabBeVisible();
    this.canAddNewNotes = this.permissionService.checkElements(this.editElement);
    this.businessContactsService.updateQualityRules();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public isBusinessContactActive() {
    return this.businessContactsService.currentBusinessContact.isActive;
  }

  public checkBusinessContactIsDeleted() {
    this.confirmBusinessContactIsDeletedBox.showDialog();
  }

  public confirmBusinessContactIsDeleted(action: string) {
    if (action === 'Yes') {
      this.businessContactsService.deleteBusinessContact(this.businessContactsService.currentBusinessContact.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(response => {
          this.notificationService.successMsg('Business Contact ' + this.businessContactsService.currentBusinessContact.name
            + ' has been deleted');
          this.businessContactsService.refreshBusinessContactList$.next(true);
          this.navigationService.navigateTo(RouteUtilitiesConstants.BUSINESS_CONTACTS);
        });
    }
  }

  public confirmExitUnsavedBusinessContact(action: string) {
    if (action === 'Yes') {
      this.businessContactsService.contactEdit = new BusinessContact();
      this.navigationService.back();
    }
  }

  public isBusinessContactFormDirty(): boolean {
    return (this.businessContactInformationComponent != null && this.businessContactInformationComponent.isInformationFormDirty())
      || (this.businessContactContactsComponent != null && this.businessContactContactsComponent.isContactsFormDirty())
      || (this.businessContactSkillsComponent != null && this.businessContactSkillsComponent.isServicesFormDirty())
      || (this.businessContactAddressComponent != null && this.businessContactAddressComponent.isAddressFormDirty());
  }

  public saveAddress(): void {
    this.saveBusinessContactAddress();
    this.businessContactsService.editingAddress = false;
  }

  public saveContact(): void {
    this.saveBusinessContactContact();
  }

  public onSaveIdentification(contact: BusinessContact): void {
    this.applySavedBusinessContact(contact);
    this.businessContactsService.canShopsTabBeVisible();
    this.businessContactsService.updateQualityRules();
    this.businessContactsService.editingIdentification = false;
  }

  public goBack(): void {
    if (this.isBusinessContactFormDirty()) {
      this.confirmExitUnsavedBusinessContactBox.showDialog();
    } else {
      if (this.businessContactsService.newContactJustSaved) {
        this.businessContactsService.newContactJustSaved = false;
        this.businessContactsService.contactEdit = new BusinessContact();
        this.navigationService.navigateTo(RouteUtilitiesConstants.BUSINESS_CONTACTS);
      } else {
        this.businessContactsService.contactEdit = new BusinessContact();
        this.navigationService.back();
      }
    }
  }

  public saveServices(): void {
    let errorFound: boolean = false;
    for (const service of this.businessContactsService.contactEdit.services) {
      if (!errorFound && service.personnel != null) {
        for (let i = 0; i < service.personnel.length; i++) {
          if (!service.personnel[i].contact.isDeleted){
            const firstName: string = service.personnel[i].contact.firstName;
            const lastName: string = service.personnel[i].contact.lastName;
            const email: string = service.personnel[i].contact.email;
            if (!errorFound) {
              for (let j = i + 1; j < service.personnel.length; j++) {
                if (!service.personnel[j].contact.isDeleted) {
                  if (firstName.toUpperCase() === service.personnel[j].contact.firstName.toUpperCase() &&
                    lastName.toUpperCase() === service.personnel[j].contact.lastName.toUpperCase() &&
                    email.toUpperCase() === service.personnel[j].contact.email.toUpperCase()) {
                    if (email !== '') {
                      this.notificationService.errorMsg(firstName + ' ' + lastName + ', with Email ' + email + ', is already defined.');
                    } else {
                      this.notificationService.errorMsg(firstName + ' ' + lastName + ' is already defined.');
                    }
                    errorFound = true;
                    break;
                  }
                }
              }
            }
          }
        }
      }
    }
    if (!errorFound) {
      this.saveBusinessContactSkills();
    }
  }

  public saveBusinessContactContact(): void {
    this.businessContactsService.saveBusinessContactContact().pipe(takeUntil(this.destroy$)).subscribe(contact => {
      this.applySavedBusinessContact(contact);
      this.businessContactsService.editingContact = false;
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
      this.resetSkillStates();
      this.businessContactsService.editingServices = false;
    });
  }

  private resetSkillStates(): void {
    for (const service of this.businessContactsService.contactEdit.services) {
      this.businessContactsService.setSkillEditingState(service.skillRef.name, false);
    }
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
    this.businessContactsService.canEditActiveFlag = this.isBusinessContactActive();
    this.businessContactsService.currentBusinessContact.notes = contact.notes;
    // remain on the same tab you Saved from
    if (this.businessContactsService.tabControl.shopsTabActive === true) {
      this.servicesTabLink.nativeElement.click();
    } else if (this.businessContactsService.tabControl.notesTabActive === true) {
      this.notesTabLink.nativeElement.click();
    } else {
      this.detailsTabLink.nativeElement.click();
    }
  }

  public setActiveTabToDetails(): void {
    this.businessContactsService.setActiveTabToDetails();
  }

  public setActiveTabToSkills(): void {
    this.loadBusinessContacts();
    this.subscribeToBusinessContactsAfterUpdate();
    this.businessContactsService.setActiveTabToShops();
  }

  public setActiveTabToNotes(): void {
    this.loadBusinessContacts();
    this.subscribeToBusinessContactsAfterUpdate();
    this.businessContactsService.setActiveTabToNotes();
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
          person.dutyTitle = personnel.contact.dutyTitle;
          person.rankGrade = personnel.contact.rankGrade;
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
      this.businessContactSkillsComponent.businessContactsDataWrapper.populateDataList(this.businessContactsData, true);
      this.businessContactsService.loadBusinessContactsList = true;
    }
  }

  public saveNote(noteToSave: Note): void {
    this.businessContactsService.saveNote(noteToSave).pipe(
      takeUntil(this.destroy$)
    ).subscribe((contact) => {
      this.applySavedBusinessContact(contact);
    });
  }

  public removeNote(noteToRemove: Note): void {
    this.businessContactsService.removeNote(noteToRemove).pipe(
      takeUntil(this.destroy$)
    ).subscribe((contact) => {
      this.applySavedBusinessContact(contact);
    });
  }

}
