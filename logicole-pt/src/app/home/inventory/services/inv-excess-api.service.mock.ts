import {InvExcess} from '../models/inv-excess.model';
import {InvPotentialExcess} from '../models/inv-potential-excess.model';
import { Observable, of } from 'rxjs';

export class InvExcessApiServiceMock {


  public acceptExcessRequestFromCustomer(reportIndex: number, requestIndex: number, excess: InvExcess): Observable<InvExcess> {
    return of();
  }

  public adjustExcessQty(excess: InvExcess): Observable<InvExcess> {
    return of();
  }

  public cancelExcessRequest(excessId: string) {
    return of();
  }

  public getActiveExcessRequestsFromCustomers() {
    return of();
  }

  public getAllActiveExcessReports() {
    return of();
  }

  public getAllExcessRequests() {
    return of();
  }

  public getExcessDelinquentLogBayRequests() {
    return of();
  }

  public getExcessDetailById(excessId: string) {
    return of(new InvExcess());
  }

  public getExcessLogBayHistory() {
    return of();
  }

  public getExcessLogBayShippingStatus() {
    return of();
  }

  public getExcessReportsByOrgId(reportingOrganizationId: string) {
    return of();
  }

  public getExcessRequestsByOrgId(requestingOrganizationId: string) {
    return of();
  }

  public getMyExcessReportsWithActiveRequests() {
    return of();
  }

  public getPotentialExcessByOrgId(orgId: string) {
    return of();
  }

  public rejectExcessRequestFromCustomer(reportIndex: number, requestIndex: number, excess: InvExcess): Observable<InvExcess> {
    return of();
  }

  public requestExcess(qtyRequested: number, requestingOrganizationId: string, excess: InvExcess): Observable<InvExcess> {
    return of();
  }

  public reportExcess(potentialExcess: InvPotentialExcess): Observable<InvExcess> {
    return of();
  }

  public returnToDRMO(excess: InvExcess): Observable<InvExcess> {
    return of();
  }

  public searchLogBay(searchString: string, hasQuantityAvailable: boolean, isActive: boolean) {
    return of();
  }

  public getAllAvailableLogBayItems() {
    return of();
  }

}
