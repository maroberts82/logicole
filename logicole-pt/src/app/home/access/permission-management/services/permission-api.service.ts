import {Injectable} from '@angular/core';
import {PermElement, PermEndpoint, PermissionDetailed, PermState, Role} from '@lc-app-models';
import {BehaviorSubject, Observable} from 'rxjs';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {map, tap} from 'rxjs/operators';
import {LoaderService} from '../../../../services/loader.service';
import {PermReport} from '../../../../models/perm-report.model';

@Injectable()
export class PermissionApiService extends ApiService {
  private serviceName: string = 'Permission Service';
  public permissionData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.PERMISSION_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  // uses permissionDetailed model - includes elements, states and endpoints - used to access
  // Permissions for CRUD by Permission Management
  public getFullPermissions(): Observable<PermissionDetailed[]> {
    return this.get('getFullPermissions').pipe(
      map((permissions: Array<any>) => {
        const mappedPermissions = [];
        permissions.forEach(permission => {
          mappedPermissions.push({
            id: permission.id,
            name: permission.name,
            description: permission.description,
            functionalArea: permission.functionalArea,
            elementRefs: permission.elementRefs || permission.elements || [],
            stateRefs: permission.stateRefs || permission.states || [],
            endpointRefs: permission.endpointRefs || permission.endpoints || [],
            reportRefs: permission.reportRefs || permission.reports || [],
            updatedDate: permission.updatedDate,
            updatedBy: permission.updatedBy
          });
        });
        return mappedPermissions;
      })
    );
  }

  public getPermissionById(id: string): Observable<PermissionDetailed> {
    return this.get('getPermissionById?id=' + id);
  }

  public loadFunctionalAreaOptions(): Observable<string[]> {
    return this.get('getRoleFunctionalAreaConfigs').pipe(
      map(functionalAreaConfig => {
        const functionalAreaOptions = [];
        functionalAreaConfig.forEach(functionalArea => functionalAreaOptions.push(functionalArea.option));
        return functionalAreaOptions;
      })
    );
  }

  public refreshEndpointCache(): Observable<Boolean> {
    return this.get('refreshEndpointCache');
  }

  public getRolesRelatedToPermission(permId: string): Observable<string[]> {
    return this.get('getRoleNamesRelatedToPermission?permId=' + permId);
  }

  public createPermission(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return this.post('createPermission', permission).pipe(
      tap(() => this.permissionData$.next(true))
    );
  }

  public savePermissionInformation(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return this.post('savePermission', permission).pipe(
      tap(() => this.permissionData$.next(true))
    );
  }

  public deletePermissionById(id: string) {
    return this.get('deletePermissionById?id=' + id).pipe(
      tap(() => this.permissionData$.next(true))
    );
  }

  // Endpoints
  public savePermissionEndpoints(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return this.post('savePermissionEndpoints', permission);
  }

  public getEndpoints(): Observable<PermEndpoint[]> {
    return this.get('getAllEndpointsNotCached');
  }

  public checkDuplicateEndpoint(businessMethod: string): Observable<boolean> {
    return this.get('doesEndpointExistByBusinessMethod?businessMethod=' + businessMethod);
  }

  public createEndpoint(endpoint: PermEndpoint): Observable<PermEndpoint> {
    return this.post('createEndpoint', endpoint);
  }

  public saveEndpoint(endpoint: PermEndpoint): Observable<PermEndpoint> {
    return this.post('saveEndpoint', endpoint);
  }

  public deleteEndpoint(id: string): Observable<Boolean> {
    return this.get('deleteEndpoint?id=' + id);
  }

  public getPermNamesByEndpoint(endpointName: string): Observable<string[]> {
    return this.get('getPermNamesByEndpoint?endpointName=' + endpointName);
  }

  public addEndpointFeatureFlag(endpoint: PermEndpoint): Observable<PermEndpoint> {
    return this.post(`addEndpointFeatureFlag`, endpoint);
  }

  public removeEndpointFeatureFlag(endpoint: PermEndpoint): Observable<PermEndpoint> {
    return this.post(`removeEndpointFeatureFlag`, endpoint);
  }

  // States
  public savePermissionStates(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return this.post('savePermissionStates', permission);
  }

  public getStates(): Observable<PermState[]> {
    return this.get('getAllStates');
  }

  public checkDuplicateState(stateName: string): Observable<boolean> {
    return this.get('doesStateExistByName?stateName=' + stateName);
  }

  public createState(state: PermState): Observable<PermState> {
    return this.post('createState', state);
  }

  public saveState(state: PermState): Observable<PermState> {
    return this.post('saveState', state);
  }

  public deleteState(id: string): Observable<Boolean> {
    return this.get('deleteState?id=' + id);
  }

  public getPermNamesByState(stateName: string): Observable<string[]> {
    return this.get('getPermNamesByState?stateName=' + stateName);
  }

  public addStateFeatureFlag(state: PermState): Observable<PermState> {
    return this.post(`addStateFeatureFlag`, state);
  }

  public removeStateFeatureFlag(state: PermState): Observable<PermState> {
    return this.post(`removeStateFeatureFlag`, state);
  }

  // Elements
  public savePermissionElements(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return this.post('savePermissionElements', permission);
  }

  public getElements(): Observable<PermElement[]> {
    return this.get('getAllElements');
  }

  public checkDuplicateElement(elementName: string) {
    return this.get('doesElementExistByName?elementName=' + elementName);
  }

  public createElement(element: PermElement) {
    return this.post('createElement', element);
  }

  public saveElement(element: PermElement) {
    return this.post('saveElement', element);
  }

  public deleteElement(id: string): Observable<Boolean> {
    return this.get('deleteElement?id=' + id);
  }

  public getPermNamesByElement(elementName: string): Observable<string[]> {
    return this.get('getPermNamesByElement?elementName=' + elementName);
  }

  public addElementFeatureFlag(element: PermElement): Observable<PermElement> {
    return this.post(`addElementFeatureFlag`, element);
  }

  public removeElementFeatureFlag(element: PermElement): Observable<PermElement> {
    return this.post(`removeElementFeatureFlag`, element);
  }

  // Reports
  public savePermissionReports(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return this.post('savePermissionReports', permission);
  }

  public getReports(): Observable<PermReport[]> {
    return this.get('getAllReports');
  }

  public checkDuplicateReport(reportName: string) {
    return this.get('doesReportExistByName?reportName=' + reportName);
  }

  public createReport(report: PermReport) {
    return this.post('createReport', report);
  }

  public saveReport(report: PermReport) {
    return this.post('saveReport', report);
  }

  public deleteReport(id: string): Observable<Boolean> {
    return this.get('deleteReport?id=' + id);
  }

  public getPermNamesByReport(reportName: string): Observable<string[]> {
    return this.get('getPermNamesByReport?reportName=' + reportName);
  }

  public addReportFeatureFlag(report: PermReport): Observable<PermReport> {
    return this.post('addReportFeatureFlag', report);
  }

  public removeReportFeatureFlag(report: PermReport): Observable<PermReport> {
    return this.post('removeReportFeatureFlag', report);
  }
}
