import {Observable, of} from 'rxjs';
import {BusinessContact} from '../models/business-contact.model';
import {BusinessContactSearch} from '../models/business-contact-search.model';
import {Service} from '../models/service.model';
import {Address} from '../../../asset/classification/manufacturer/models/address.model';
import {SkillRef} from '../../../asset/maintenance-procedures/models/skill-ref.model';
import {Contact, Note, OrganizationRef} from '@lc-app-models';

export class BusinessContactsApiServiceMock {

  constructor() {
  }

  public findContacts(searchString: string, searchFields: string[]): Observable<BusinessContact[]> {
    return of([]);
  }

  public getSearchFields(): Observable<String[]> {
    return of([]);
  }

  public getBusinessContactById(id: string): Observable<BusinessContact> {
    return of(new BusinessContact());
  }

  public getAllBusinessContactsSearch(): Observable<BusinessContactSearch[]> {
    return of([new BusinessContactSearch]);
  }

  public addNewBusinessContact(businessContact: BusinessContact) {
    return of(new BusinessContact());
  }

  public saveBusinessContact(businessContact: BusinessContact) {
    return of(new BusinessContact());
  }

  public saveBusinessContactInformation(id: string, name: string, types: Array<string>) {
    return of(new BusinessContact());
  }

  public saveBusinessContactOrganization(id: string, scopeNodeRefs: Array<OrganizationRef>) {
    return of(new BusinessContact());
  }

  public saveBusinessContactContact(id: string, contact: Contact) {
    return of(new BusinessContact());
  }

  public saveBusinessContactAddress(id: string, address: Address) {
    return of(new BusinessContact());
  }

  public saveBusinessContactSkills(id: string, skills: Array<Service>) {
    return of(new BusinessContact());
  }

  public getAllSkills(): Observable<SkillRef[]> {
    return of();
  }
  public saveNote(id: string, noteToSave: Note) {
    return of(new BusinessContact());
  }

  public removeNote(id: string, note: Note) {
    return of(new BusinessContact());
  }
  public getBusinessContactTypes(): Observable<Array<string>> {
    return of([]);
  }
}
