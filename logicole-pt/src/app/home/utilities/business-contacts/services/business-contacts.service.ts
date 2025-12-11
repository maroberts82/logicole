import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Injectable} from '@angular/core';
import {BusinessContact} from '../models/business-contact.model';
import {BusinessContactsApiService} from './business-contacts-api-service';
import {Service} from '../models/service.model';
import {Personnel} from '../models/personnel.model';
import {Contact, Note, PhoneNumber} from '@lc-app-models';
import {BehaviorSubject, Observable} from 'rxjs';
import {ElementConstants} from '../../../../constants';
import {BusinessPersonnelSearch} from '../models/business-personnel-search.model';
import {DmlesTitleCasePipe} from '../../../../pipes/dmles-title-case.pipe';
import {BusinessContactSearch} from '../models/business-contact-search.model';
import {SkillRef} from '../../../asset/maintenance-procedures/models/skill-ref.model';
import {Address} from '../../../asset/classification-request/models/address.model';
import {PermissionService} from '../../../../services/permission.service';
import {SearchInput} from '../../../../models/search-input.model';
import {RouteUtilitiesConstants} from '../../constants/route-utilities.constants.ts';
import {ElementUtilitiesConstants} from '../../constants/element-utilities.constants';

class SelectionWrapper {
  public text?: string;
}

@Injectable()
export class BusinessContactsService {
  private serviceName: string = 'Business Contacts Service';
  public readonly ENVIRONMENTAL_SERVICE_OUTSOURCED = 'Environmental Service Outsourced';
  public readonly MAINTENANCE_ACTIVITY_OUTSOURCED = 'Maintenance Activity Outsourced';
  public readonly ENVIRONMENTAL_SERVICE_IN_HOUSE = 'Environmental Service In-house';
  public readonly MAINTENANCE_ACTIVITY_IN_HOUSE = 'Maintenance Activity In-house';
  public readonly GOVERNMENT_AGENCY = 'Government Agency';
  public currentBusinessContact: BusinessContact;
  public loadingBusinessContact: boolean;
  public loadBusinessContactsList: boolean;
  public newBusinessContact: boolean = false;
  public contactEdit: BusinessContact;
  public skills: Array<SkillRef> = [];
  public loadingSkills: boolean = false;
  public skillTypes: object[] = [];
  public skillsToList: Array<string> = [];
  public collapseServices: boolean[] = [];
  public businessContactsList: Array<BusinessPersonnelSearch> = [];
  public canEditActiveFlag: boolean = false;
  public editAllowed: boolean = false;
  public editingIdentification: boolean = false;
  public editingAccess: boolean = false;
  public editingContact: boolean = false;
  public editingAddress: boolean = false;
  public editingServices: boolean = false;
  public preSelectionIds: string[] = [];
  public skillBeingEdited: string = '';
  public skillParameters = [];
  public newSkillAdded: string = '';
  public unsavedSkill: boolean = false;
  public newContactJustSaved: boolean = false;
  public canShowShopsTab: boolean = false;
  public canUpdateQualityControl: boolean = false;
  public canUpdateQualityAssurance: boolean = false;
  public canUpdateQualityAssurancePercent: boolean = false;
  public canUpdateQualityAssuranceOrganization: boolean = false;

  public tabControl = {
    detailsTabActive: true,
    shopsTabActive: false,
    notesTabActive: false,
  };

  public readonly outsourcedContactTypes: Array<string> = [
    this.ENVIRONMENTAL_SERVICE_OUTSOURCED,
    this.MAINTENANCE_ACTIVITY_OUTSOURCED
  ];

  public readonly inHouseContactTypes: Array<string> = [
    this.ENVIRONMENTAL_SERVICE_IN_HOUSE,
    this.MAINTENANCE_ACTIVITY_IN_HOUSE
  ];

  public shopContactTypes: Array<string> = [
    this.ENVIRONMENTAL_SERVICE_IN_HOUSE,
    this.MAINTENANCE_ACTIVITY_IN_HOUSE,
    this.ENVIRONMENTAL_SERVICE_OUTSOURCED,
    this.MAINTENANCE_ACTIVITY_OUTSOURCED,
    this.GOVERNMENT_AGENCY
  ];

  public titleOptions = [
    {
      text: 'Dr', value: 'Dr'
    },
    {
      text: 'Miss', value: 'Miss'
    },
    {
      text: 'Mr', value: 'Mr'
    },
    {
      text: 'Mrs', value: 'Mrs'
    },
    {
      text: 'Ms', value: 'Ms'
    },
    {
      text: 'Mx', value: 'Mx'
    }
  ];

  public selectedTypeOptions: SelectionWrapper[] = [];

  public refreshBusinessContactList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor(private loginService: LoginService,
              private dmlesTitleCasePipe: DmlesTitleCasePipe,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private businessContactApiService: BusinessContactsApiService,
              private permissionService: PermissionService) {
    this.logger.debug(`${this.serviceName} - Start`);

  }

  public static getPrimaryContact(businessContact: BusinessContact): Contact {
    const primaryContact = businessContact.contacts.find(contact => contact.isPrimary);
    return (primaryContact)
      ? new Contact(primaryContact)
      : new Contact();
  }

  public initializeContactEdit() {
    this.contactEdit = new BusinessContact(this.currentBusinessContact);

    this.contactEdit.services.forEach(service => {

      if (this.businessContactsList.filter(r => service.skillRef.name.includes(r.skill)).length === 0) {
        service.isFiltered = true;
      } else {
        service.isFiltered = false;
        service.personnel.forEach(person => {
          if (this.businessContactsList.filter(s => person.personnelId.includes(s.personnelId)).length === 0) {
            person.isFiltered = true;
          } else {
            person.isFiltered = false;
          }
        });
      }

      this.updateQualityRules();
    });

    this.collapseServices = [];
    for (const service of this.contactEdit.services) {
      service.skillRef.name = this.dmlesTitleCasePipe.transform(service.skillRef.name);
      this.collapseServices.push((this.newBusinessContact ? false : true));
    }
    this.findSkillsToList();
  }

  public changeBusinessContactActiveStatus(): void {
    this.initializeContactEdit();
    const status = !this.currentBusinessContact.isActive;

    this.setBusinessContactActiveStatus(status)
      .subscribe(businessContact => {
        this.currentBusinessContact = businessContact;
        this.contactEdit.isActive = status;
        this.canEditActiveFlag = status;
        const msg = status
          ? `Business Contact ${this.currentBusinessContact.name} has been set to Active`
          : `Business Contact ${this.currentBusinessContact.name} has been set to Inactive`;
        this.notificationService.successMsg(msg);
        this.refreshBusinessContactList$.next(true);
      });
  }

  public addAddressToPerson(person: Personnel) {
    if (person) {
      person.address = new Address();
    }
  }

  public addFaxPhoneNumber(service: Service, personnel: Personnel) {
    this.addNewPhoneNumber(service, personnel, 'FAX');
  }

  public addAlternatePhoneNumber(service: Service, personnel: Personnel) {
    this.addNewPhoneNumber(service, personnel, 'ALTERNATE');
  }

  public addMobilePhoneNumber(service: Service, personnel: Personnel) {
    this.addNewPhoneNumber(service, personnel, 'MOBILE');
  }

  public addWorkPhoneNumber(service: Service, personnel: Personnel) {
    this.addNewPhoneNumber(service, personnel, 'WORK');
  }

  private addNewPhoneNumber(service: Service, personnel: Personnel, type: string) {
    if (service) {
      for (const person of service.personnel) {
        if (person.contact.email === personnel.contact.email) {
          const newNumber = new PhoneNumber();
          newNumber.phoneNumberType = type;
          person.contact.phoneNumbers.push(newNumber);
        }
      }
    }
  }

  private filterEmptyContactPhoneNumbers(): void {
    this.contactEdit.contacts = this.contactEdit.contacts.map(contact => {
      contact.phoneNumbers = this.filterEmptyPhoneNumbers(contact.phoneNumbers);
      return contact;
    });
  }

  private filterEmptyPhoneNumbers(phoneNumbers: Array<PhoneNumber>): Array<PhoneNumber> {
    return phoneNumbers.filter(phone => (phone.value?.trim() || '') !== '');
  }

  public addPersonnelToService(service: Service) {
    if (service) {
      const newPersonnel = new Personnel();
      newPersonnel.isNewRecord = true;
      service.personnel.push(newPersonnel);
    }
  }

  public addServiceType(type: string) {
    const newService: Service = new Service();
    const newServiceSearch: BusinessPersonnelSearch = new BusinessPersonnelSearch();
    for (const skill of this.skills) {
      if (skill.name === type) {
        newService.skillRef = new SkillRef();
        newService.skillRef.name = skill.name;
        newService.skillRef.code = skill.code;
        newService.skillRef.id = skill.id;
        newServiceSearch.skill = skill.name;
        break;
      }
    }
    this.contactEdit.services.push(newService);
    this.businessContactsList.push(newServiceSearch);
    if (!this.newBusinessContact) {
      this.setAllSkillsNonEdit();
    }
    this.setSkillCollapsedState(newService.skillRef.name, false);
    this.newSkillAdded = newService.skillRef.name;
    this.editingServices = true;
    this.collapseServices.push(false);
    this.findSkillsToList();
  }

  public findSkillsToList() {
    this.skillsToList = [];
    for (const skill of this.skills) {
      this.skillsToList.push(skill.name);
    }
    for (const service of this.contactEdit.services) {
      for (let i = 0; i < this.skillsToList.length; i++) {
        if (service.skillRef.name.toUpperCase() === this.skillsToList[i].toUpperCase()) {
          this.skillsToList.splice(i, 1);
          break;
        }
      }
    }
  }

  public getAllSkills() {
    this.loadingSkills = true;
    this.businessContactApiService.getAllSkills().subscribe(allSkills => {
      this.skills = allSkills;
      this.skillTypes = [];
      this.skillsToList = [];
      for (const skill of this.skills) {
        const newSkill = {value: skill.name, text: skill.name};
        this.skillTypes.push(newSkill);
        this.skillsToList.push(skill.name);
      }
      this.initializeSkillParameters();
      this.loadingSkills = false;
    });
  }

  public getBusinessContactById(id: string) {
    this.loadingBusinessContact = true;
    this.businessContactApiService.getBusinessContactById(id).subscribe(contact => {
      this.currentBusinessContact = contact;
      this.contactEdit = contact;
      this.editAllowed = this.canEditByManagedByNode();
      this.loadPreSelectedTypes();
      this.loadingBusinessContact = false;
      this.newContactJustSaved = false;
      this.navigationService.navigateTo(RouteUtilitiesConstants.BUSINESS_CONTACT_DETAILS); // Business Contact Details
    });
  }

  public getAllBusinessContactsSearch(searchInput: SearchInput): Observable<BusinessContactSearch[]> {
    return this.businessContactApiService.getAllBusinessContactsSearch(searchInput);
  }

  public removePersonnelFromService(service: Service, person: Personnel) {
    if (service) {
      for (let i = 0; i < service.personnel.length; i++) {
        if (service.personnel[i].contact.firstName === person.contact.firstName &&
          service.personnel[i].contact.lastName === person.contact.lastName &&
          service.personnel[i].laborRate === person.laborRate &&
          service.personnel[i].contact.dutyTitle === person.contact.dutyTitle &&
          service.personnel[i].contact.email === person.contact.email) {
          service.personnel.splice(i, 1);
          break;
        }
      }
    }
  }

  public removePhoneNumberFromPerson(person: Personnel, phoneNumber: PhoneNumber) {
    if (person) {
      for (let i = 0; i < person.contact.phoneNumbers.length; i++) {
        if (person.contact.phoneNumbers[i].phoneNumberType === phoneNumber.phoneNumberType && person.contact.phoneNumbers[i].value === phoneNumber.value) {
          person.contact.phoneNumbers.splice(i, 1);
          break;
        }
      }
    }
  }

  public removeAddressFromPerson(person: Personnel) {
    if (person) {
      person.address = null;
    }
  }

  public removeService(service: Service) {
    for (let i = 0; i < this.contactEdit.services.length; i++) {
      if (service.skillRef.name === this.contactEdit.services[i].skillRef.name) {
        this.contactEdit.services.splice(i, 1);
        this.collapseServices.splice(i, 1);
        break;
      }
    }
    for (let i = 0; i < this.businessContactsList.length; i++) {
      if (service.skillRef.name === this.businessContactsList[i].skill) {
        this.businessContactsList.splice(i, 1);
        break;
      }
    }
    this.findSkillsToList();
  }

  public saveBusinessContact() {
    this.filterEmptyContactPhoneNumbers();
    if (this.isValid()) {
      this.fetchNewTypes();
      if (this.contactEdit.id) {
        return this.businessContactApiService.saveBusinessContact(this.contactEdit);
      } else {
        return this.businessContactApiService.addNewBusinessContact(this.contactEdit);
      }
    }
  }

  public saveBusinessContactInformation() {
    if (this.isValid()) {
      this.fetchNewTypes();
      return this.businessContactApiService.saveBusinessContactInformation(this.contactEdit);
    }
  }

  public saveBusinessContactContact() {
    this.filterEmptyContactPhoneNumbers();
    if (this.isValid()) {
      return this.businessContactApiService.saveBusinessContactContacts(this.contactEdit.id, this.contactEdit.contacts);
    }
  }

  public saveBusinessContactAddress() {
    if (this.isValid()) {
      return this.businessContactApiService.saveBusinessContactAddress(this.contactEdit.id, this.contactEdit.address);
    }
  }

  public saveBusinessContactSkills() {
    if (this.isValid()) {
      return this.businessContactApiService.saveBusinessContactSkills(this.contactEdit.id, this.contactEdit.services);
    }
  }

  public setBusinessContactActiveStatus(status: boolean): Observable<BusinessContact> {
    if (this.isValid()) {
      return this.businessContactApiService.setBusinessContactInActive(this.contactEdit.id, status);
    }
  }

  private isValid() {
    let valid: boolean = false;
    if (!this.contactEdit.name) {
      this.notificationService.errorMsg('Business Contact Name is required');
    } else {
      valid = true;
    }
    return valid;
  }

  public deleteBusinessContact(id: string) {
    return this.businessContactApiService.deleteBusinessContact(id);
  }

  public canEditByManagedByNode(): boolean {
    if (this.currentBusinessContact.managedByNodeRef.id === this.loginService.getCurrentUserProfileNodeRefId()) {
      return true;
    } else {
      return false;
    }
  }

  public getCurrentUserNodeRefName(): string {
    return this.loginService.getCurrentUserProfileNodeRefName();
  }

  public getCurrentContactNodeRefName(): string {
    if (this.currentBusinessContact) {
      return this.currentBusinessContact.managedByNodeRef.name;
    } else {
      return '';
    }
  }

  public initializeSkillParameters() {
    this.skillParameters = [];
    this.skills.forEach(skill => {
      const parameter = {
        name: skill.name, collapsed: true, editing: false
      };
      this.skillParameters.push(parameter);
    });
  }

  public isSkillCollapsed(skillName: string) {
    for (const parameter of this.skillParameters) {
      if (parameter.name === skillName) {
        return parameter.collapsed;
      }
    }
  }

  public setSkillCollapsedState(skillName: string, state: boolean) {
    for (const parameter of this.skillParameters) {
      if (parameter.name === skillName) {
        parameter.collapsed = state;
        break;
      }
    }
  }

  public toggleSkillCollapsed(skillName: string) {
    for (const parameter of this.skillParameters) {
      if (parameter.name === skillName) {
        parameter.collapsed = !parameter.collapsed;
        break;
      }
    }
  }

  public isSkillBeingEdited(skillName: string) {
    for (const parameter of this.skillParameters) {
      if (parameter.name === skillName) {
        return parameter.editing;
      }
    }
  }

  public setSkillEditingState(skillName: string, state: boolean) {
    for (const parameter of this.skillParameters) {
      if (parameter.name === skillName) {
        parameter.editing = state;
        break;
      }
    }
  }

  public setAllSkillsNonEdit() {
    for (const parameter of this.skillParameters) {
      parameter.editing = false;
    }
  }

  public loadPreSelectedTypes() {
    if (this.contactEdit) {
      this.selectedTypeOptions = [];
      for (const type of this.contactEdit.types) {
        const entry = {text: type};
        this.selectedTypeOptions.push(entry);
      }
    }
  }

  private fetchNewTypes() {
    if (this.contactEdit) {
      this.contactEdit.types = [];
      if (this.selectedTypeOptions.length > 0) {
        for (const type of this.selectedTypeOptions) {
          this.contactEdit.types.push(type.text);
        }
      }
    }
  }

  public saveNote(noteToSave: Note) {
    return this.businessContactApiService.saveNote(this.contactEdit.id, noteToSave);
  }

  public removeNote(noteToRemove: Note) {
    return this.businessContactApiService.removeNote(this.contactEdit.id, noteToRemove);
  }

  public typesSelectedValid() {
    let isValid: boolean = false;
    if (this.selectedTypeOptions && this.selectedTypeOptions.length > 0) {
      isValid = true;
    } else {
      this.notificationService.warningMsg('Type is a required field.');
    }
    return isValid;
  }

  public canShopsTabBeVisible() {
    this.canShowShopsTab = this.currentBusinessContact.types.some(type => this.shopContactTypes.includes(type));
    if (!this.canShowShopsTab && this.tabControl.shopsTabActive === true) {
      this.setActiveTabToDetails();
    }
  }

  public updateQualityRules(): void {
    this.canUpdateQualityAssurancePercent = this.permissionService.checkElements(ElementUtilitiesConstants.BUSINESS_CONTACT_QUALITY_ASSURANCE_PERCENT);

    if (this.canUpdateQualityAssurancePercent) {
      if (!this.selectedTypeOptions.some(type => this.outsourcedContactTypes.includes(type.text))) {
        this.canUpdateQualityAssurancePercent = false;
      }
    }

    if (this.newBusinessContact || this.editingIdentification) {
      this.canUpdateQualityControl = this.permissionService.checkElements(ElementUtilitiesConstants.BUSINESS_CONTACT_QUALITY_CONTROL)
        && this.selectedTypeOptions.some(type => this.shopContactTypes.includes(type.text));
      this.canUpdateQualityAssurance = this.permissionService.checkElements(ElementUtilitiesConstants.BUSINESS_CONTACT_QUALITY_ASSURANCE)
        && this.selectedTypeOptions.some(type => this.shopContactTypes.includes(type.text));
      this.canUpdateQualityAssuranceOrganization = this.permissionService.checkElements(ElementUtilitiesConstants.BUSINESS_CONTACT_GOVERNMENT_AGENCY)
        && this.selectedTypeOptions.some(type => this.shopContactTypes.includes(type.text));

    } else {
      this.canUpdateQualityControl = this.permissionService.checkElements(ElementUtilitiesConstants.BUSINESS_CONTACT_QUALITY_CONTROL)
        && this.currentBusinessContact.types.some(type => this.shopContactTypes.includes(type));
      this.canUpdateQualityAssurance = this.permissionService.checkElements(ElementUtilitiesConstants.BUSINESS_CONTACT_QUALITY_ASSURANCE)
        && this.currentBusinessContact.types.some(type => this.shopContactTypes.includes(type));
      this.canUpdateQualityAssuranceOrganization = this.permissionService.checkElements(ElementUtilitiesConstants.BUSINESS_CONTACT_GOVERNMENT_AGENCY)
        && this.currentBusinessContact.types.some(type => this.shopContactTypes.includes(type));
    }
  }

  public setActiveTabToDetails() {
    this.tabControl.detailsTabActive = true;
    this.tabControl.shopsTabActive = false;
    this.tabControl.notesTabActive = false;
  }

  public setActiveTabToShops() {
    this.tabControl.detailsTabActive = false;
    this.tabControl.shopsTabActive = true;
    this.tabControl.notesTabActive = false;
  }

  public setActiveTabToNotes() {
    this.tabControl.detailsTabActive = false;
    this.tabControl.shopsTabActive = false;
    this.tabControl.notesTabActive = true;
  }

  public createNewBusinessContact(): void {
    // check whether the managedBy node is RP functionality enabled
    const managedByNodeId = this.loginService.getCurrentUserProfileNodeRefId();
    this.businessContactApiService.isManagedByNodeRPFuncEnabled(managedByNodeId).subscribe(enabled => {
      if (!enabled) {
        this.notificationService.errorMsg('This site has Real Property Functionality disabled currently.');
      } else {
        this.newBusinessContact = true;
        this.currentBusinessContact = new BusinessContact();
        this.contactEdit = new BusinessContact();
        this.navigationService.navigateTo(RouteUtilitiesConstants.NEW_BUSINESS_CONTACT); // New Business Contact
      }
    });
  }

}
