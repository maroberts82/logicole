import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {BusinessContact} from '../models/business-contact.model';
import {BusinessContactSearch} from '../models/business-contact-search.model';
import {Contact, Note, OrganizationRef} from '@lc-app-models';
import {Service} from '../models/service.model';
import {SkillRef} from '../../../asset/maintenance-procedures/models/skill-ref.model';
import {Address} from '../../../asset/classification/manufacturer/models/address.model';
import {SearchInput} from '../../../../models/search-input.model';

@Injectable({
  providedIn: 'root'
})
export class BusinessContactsApiService extends ApiService {

  private serviceName: String = 'Business Contacts API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSET_BUSINESS_CONTACT_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public findContacts(searchString: string, specificSkill: string, specificType: string, searchFields: string[]): Observable<BusinessContact[]> {
    return this.post(`findContacts?searchString=${searchString}&specificSkill=${specificSkill}&specificType=${specificType}`, searchFields);
  }

  public getSearchFields(excludedSearchFields: string[]): Observable<string[]> {
    return this.post(`getSearchFields`, excludedSearchFields);
  }

  public getBusinessContactById(id: string): Observable<BusinessContact> {
    return this.get(`getBusinessContactById?id=${id}`);
  }

  public getAllBusinessContactsSearch(searchInput: SearchInput): Observable<BusinessContactSearch[]> {
    return this.post('getAllBusinessContactsSearch', searchInput);
  }

  public addNewBusinessContact(businessContact: BusinessContact) {
    return this.post('createNewBusinessContact', businessContact);
  }

  public saveBusinessContact(businessContact: BusinessContact) {
    return this.post('saveBusinessContact', businessContact);
  }

  public saveBusinessContactInformation(businessContact: BusinessContact) {
    return this.post(`saveBusinessContactInformation`, businessContact);
  }

  public saveBusinessContactOrganization(id: string, scopeNodeRefs: Array<OrganizationRef>) {
    return this.post(`saveBusinessContactOrganization?businessContactId=${id}`, scopeNodeRefs);
  }

  public saveBusinessContactContacts(id: string, contacts: Array<Contact>) {
    return this.post(`saveBusinessContactContacts?businessContactId=${id}`, contacts);
  }

  public saveBusinessContactAddress(id: string, address: Address) {
    return this.post(`saveBusinessContactAddress?businessContactId=${id}`, address);
  }

  public saveBusinessContactSkills(id: string, skills: Array<Service>) {
    return this.post(`saveBusinessContactServices?businessContactId=${id}`, skills);
  }

  public setBusinessContactInActive(id: string, status: boolean) {
    return this.get('setBusinessContactInActive?id=' + id + '&status=' + status);
  }

  public getAllSkills(): Observable<SkillRef[]> {
    return this.get(`getAllSkills`);
  }

  public deleteBusinessContact(id: string) {
    return this.post(`deleteBusinessContact?id=${id}`, null);
  }

  public saveNote(id: string, noteToSave: Note) {
    return this.post(`saveNote?id=${id}`, noteToSave);
  }

  public removeNote(id: string, note: Note) {
    return this.post(`removeNote?id=${id}`, note);
  }

  public getBusinessContactTypes(): Observable<Array<string>> {
    return this.get('getBusinessContactTypes');
  }

  public isManagedByNodeRPFuncEnabled(nodeId: string): Observable<boolean> {
    return this.get(`isManagedByNodeRPFuncEnabled?nodeId=${nodeId}`);
  }
}
