import {BusinessContact} from '../models/business-contact.model';
import {BusinessContactSearch} from '../models/business-contact-search.model';
import {Service} from '../models/service.model';
import {Personnel} from '../models/personnel.model';
import {PhoneNumber} from '@lc-app-models';
import {Observable, of} from 'rxjs';
import {SkillRef} from '../../../asset/maintenance-procedures/models/skill-ref.model';

export class BusinessContactsServiceMock {
  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = 'ALL';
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
  public selectedStatus: string = this.ACTIVE;
  public preSelectionIds: string[] = [];
  public canShowShopsTab: boolean = false;
  public tabControl = {
    detailsTabActive: true,
    shopsTabActive: false,
    notesTabActive: false,
  };

  constructor() {
    this.contactEdit = new BusinessContact();
  }

  public addAddressToPerson(person: Personnel) {
  }

  public addFaxPhoneNumber(service: Service, personnel: Personnel) {
  }

  public addHomePhoneNumber(service: Service, personnel: Personnel) {
  }

  public addMobilePhoneNumber(service: Service, personnel: Personnel) {
  }

  public addPersonnelToService(service: Service) {
  }

  public addServiceType(type: string) {
  }

  public addWorkPhoneNumber(service: Service, personnel: Personnel) {
  }

  public findSkillsToList() {
  }

  public getAllSkills() {
  }

  public getBusinessContactById(id: string) {
  }

  public getAllBusinessContactsSearch(selectedStatus: string): Observable<BusinessContactSearch[]> {
    return of([]);
  }

  public removePersonnelFromService(service: Service, person: Personnel) {
  }

  public removePhoneNumberFromPerson(person: Personnel, phoneNumber: PhoneNumber) {
  }

  public removeAddressFromPerson(person: Personnel) {
  }

  public removeService(service: Service) {
  }

  public saveBusinessContact() {
  }

  public setBusinessContactInActive(status: boolean) {
  }

  public deleteBusinessContact(id: string) {
  }
  public isSavedBusinessContact() {
    return false;
  }

  public canEditByManagedByNode() {
    return true;
  }

  public initializeSkillParameters() {
  }

  public isSkillCollapsed(skillName: string) {
    return true;
  }

  public setSkillCollapsedState(skillName: string, state: boolean) {
  }

  public toggleSkillCollapsed(skillName: string) {
  }

  public isSkillBeingEdited(skillName: string) {
    return false;
  }

  public setSkillEditingState(skillName: string, state: boolean) {
  }

  public setAllSkillsNonEdit() {
  }

  public loadPreSelectedTypes() {
  }

  public getCurrentUserNodeRefName(): string {
    return 'test';
  }

  public getCurrentContactNodeRefName(): string {
    return 'test';
  }

  public canShopsTabBeVisible() {
  }

  public setActiveTabToDetails() {
  }

  public setActiveTabToShops() {
  }

  public setActiveTabToNotes() {
  }

  public updateQualityRules(): void {

  }
}
