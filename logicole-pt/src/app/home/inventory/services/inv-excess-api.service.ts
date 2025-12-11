import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiService} from '../../../services/api.service';
import {InvExcess} from '../models/inv-excess.model';
import {Observable} from 'rxjs';
import {LoaderService} from '../../../services/loader.service';
import {InvPotentialExcess} from '../models/inv-potential-excess.model';

@Injectable({
  providedIn: 'root'
})
export class InvExcessApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              loaderService: LoaderService) {
    super(ApiConstants.EXCESS_API, logger, http, authenticationService, loaderService);
  }

  public acceptExcessRequestFromCustomer(reportIndex: number, requestIndex: number, excess: InvExcess): Observable<InvExcess> {
    return this.post(`acceptExcessRequestFromCustomer?reportIndex=${reportIndex}&requestIndex=${requestIndex}`, excess);
  }

  public adjustExcessQty(excess: InvExcess): Observable<InvExcess> {
    return this.post(`adjustExcessQty`, excess);
  }

  public cancelExcessRequest(excessId: string) {
    return this.post('cancelExcessRequest?excessId=', excessId);
  }

  public getActiveExcessRequestsFromCustomers() {
    return this.get('getActiveExcessRequestsFromCustomers');
  }

  public getAllActiveExcessReports() {
    return this.get('getAllActiveExcessReports');
  }

  public getAllExcessRequests() {
    return this.get('getAllExcessRequests');
  }

  public getExcessDelinquentLogBayRequests() {
    return this.get('getExcessDelinquentLogBayRequests');
  }

  public getExcessDetailById(excessId: string) {
    return this.get('getExcessDetailById?excessId=' + excessId);
  }

  public getExcessLogBayHistory() {
    return this.get('getExcessLogBayHistory');
  }

  public getExcessLogBayShippingStatus() {
    return this.get('getExcessLogBayShippingStatus');
  }

  public getExcessReportsByOrgId(reportingOrganizationId: string) {
    return this.get('getExcessReportsByOrgId?reportingOrganizationId=' + reportingOrganizationId);
  }

  public getExcessRequestsByOrgId(requestingOrganizationId: string) {
    return this.get('getExcessRequestsByOrgId?requestingOrganizationId=' + requestingOrganizationId);
  }

  public getMyExcessReportsWithActiveRequests() {
    return this.get('getMyExcessReportsWithActiveRequests');
  }

  public getPotentialExcessByOrgId(orgId: string) {
    return this.get('getPotentialExcessByOrgId?orgId=' + orgId);
  }

  public rejectExcessRequestFromCustomer(reportIndex: number, requestIndex: number, excess: InvExcess): Observable<InvExcess> {
    return this.post(`rejectExcessRequestFromCustomer?reportIndex=${reportIndex}&requestIndex=${requestIndex}`, excess);
  }

  public requestExcess(qtyRequested: number, requestingOrganizationId: string, excess: InvExcess): Observable<InvExcess> {
    return this.post(`requestExcess?qtyRequested=${qtyRequested}&requestingOrganizationId=${requestingOrganizationId}`, excess);

  }

  public reportExcess(potentialExcess: InvPotentialExcess): Observable<InvExcess> {
    return this.post(`reportExcess`, potentialExcess);
  }

  public returnToDRMO(excess: InvExcess): Observable<InvExcess> {
    return this.post(`returnToDRMO`, excess);
  }

  public searchLogBay(searchString: string, hasQuantityAvailable: boolean, isActive: boolean) {
    return this.get('searchExcessItems?searchString=' + searchString + '&hasQuantityAvailable=' + hasQuantityAvailable + '&isActive=' + isActive);
  }

  public getAllAvailableLogBayItems() {
    return this.get('getAllActiveExcessReports');
  }

}
