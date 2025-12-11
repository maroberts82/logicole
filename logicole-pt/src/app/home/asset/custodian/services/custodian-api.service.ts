import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '../../../../services/core';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '../../../../constants';
import {ApiService} from '../../../../services/api.service';
import {Observable} from 'rxjs';
import {Custodian} from '../models/custodian.model';
import {Note, OrganizationRef, UserProfile} from '@lc-app-models';
import {CustomerCustodian} from '../models/customer-custodian.model';
import {Asset} from '../../asset-management/models/asset.model';

@Injectable({
  providedIn: 'root'
})
export class CustodianApiService extends ApiService {

  private serviceName: String = 'Custodian API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.CUSTODIAN_API, logger, http, authenticationService, loaderService);
  }

  public doesCustomerHaveAccountableEquipment(id: string): Observable<boolean> {
    return this.get(`doesCustomerHaveAccountableEquipment?id=${id}`);
  }

  public getCustomerCustodiansBySite(): Observable<Array<CustomerCustodian>> {
    return this.get('getCustomerCustodiansBySite');
  }

  public getCustodianRecordById(id: string): Observable<Custodian> {
    return this.get(`getCustodianRecordById?id=${id}`);
  }

  public createCustodian(custodian: Custodian): Observable<Custodian> {
    return this.post(`createCustodian`, custodian);
  }

  public getPotentialCustodianUserProfiles(): Observable<UserProfile[]> {
    return this.get(`getPotentialCustodianUserProfiles`);
  }

  public getCustomersWithoutCustodianAtOrg(): Observable<OrganizationRef[]> {
    return this.get(`getCustomersWithoutCustodianAtOrg`);
  }

  public saveCustodianInformation(custodian: Custodian): Observable<Custodian> {
    return this.post(`saveCustodianInformation`, custodian);
  }

  public removeCustodianNote(id: string, noteToBeDeleted: Note): Observable<Custodian> {
    return this.post(`removeCustodianNote?id=${id}`, noteToBeDeleted);
  }

  public saveCustodianNote(id: string, note: Note): Observable<Custodian> {
    return this.post(`saveCustodianNote?id=${id}`, note);
  }

  public saveInventoryInformation(id: string, nextInventoryDate: Date): Observable<Custodian> {
    return this.post(`saveInventoryInformation?id=${id}`, nextInventoryDate);
  }

  public removeCustodian(id: string): Observable<boolean> {
    return this.get(`removeCustodian?id=${id}`);
  }

  public checkIfSubcustodianAssignedToCustomer(id: string): Observable<boolean> {
    return this.get(`checkIfSubcustodianAssignedToCustomer?id=${id}`);
  }

  public createSubcustodian(custodianId, subcustodian: Custodian): Observable<Custodian> {
    return this.post(`createSubcustodian?id=${custodianId}`, subcustodian);
  }

  public saveSubcustodian(subcustodian: Custodian): Observable<Custodian> {
    return this.post(`saveSubcustodian`, subcustodian);
  }

  public removeSubcustodian(id: string): Observable<boolean> {
    return this.get(`removeSubcustodian?id=${id}`);
  }

  public removeAllSubcustodiansAtCustomer(id: string): Observable<boolean> {
    return this.get(`removeAllSubcustodiansAtCustomer?id=${id}`);
  }

  public getSubCustodiansByCustomerId(customerId: string): Observable<Custodian[]> {
    return this.get(`getSubCustodiansByCustomerId?customerId=${customerId}`);
  }

  public getAssignableEquipmentByCustomerId(customerId: string): Observable<Asset[]> {
    return this.get(`getAssignableEquipmentByCustomerId?customerId=${customerId}`);
  }

  public getAssignedEquipmentForSubcustodian(subcustodianId: string): Observable<Asset[]> {
    return this.get(`getAssignedEquipmentForSubcustodian?subcustodianId=${subcustodianId}`);
  }

  public saveAssignedEquipmentForSubcustodian(ids: string[], subcustodianId: string): Observable<Asset[]> {
    return this.post(`saveAssignedEquipmentForSubcustodian?subcustodianId=${subcustodianId}`, ids);
  }
}
