import {Observable, of} from 'rxjs';
import {Custodian} from '../models/custodian.model';
import {CustomerCustodian} from '../models/customer-custodian.model';
import {OrganizationRef, UserProfile} from '@lc-app-models';

export class CustodianApiServiceMock {

  constructor() {
  }

  public doesCustomerHaveAccountableEquipment(): Observable<boolean> {
    return of();
  }

  public getCustomerCustodiansBySite(): Observable<Array<CustomerCustodian>> {
    return of([]);
  }

  public getCustodianRecordById(id: string): Observable<Custodian> {
    return of();
  }

  public createCustodian(custodian: Custodian): Observable<Custodian> {
    return of();
  }

  public getPotentialCustodianUserProfiles(): Observable<UserProfile[]> {
    return of([]);
  }

  public getCustomersWithoutCustodianAtOrg(): Observable<OrganizationRef[]> {
    return of([]);
  }

  public saveCustodianInformation(id: string, custodian: Custodian): Observable<Custodian> {
    return of(new Custodian());
  }

  public checkIfSubcustodianAssignedToCustomer(id: string): Observable<boolean> {
    return of(false);
  }

  public removeAllSubcustodiansAtCustomer(id: string): Observable<boolean> {
    return of(true);
  }
}
