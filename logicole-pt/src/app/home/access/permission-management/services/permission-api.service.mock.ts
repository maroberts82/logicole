import {Injectable} from '@angular/core';
import {PermissionDetailed, PermReport} from '@lc-app-models';
import {Observable, of} from 'rxjs';
import {PermEndpoint} from '@lc-app-models';
import {PermElement} from '@lc-app-models';
import {PermState} from '@lc-app-models';

export class PermissionApiServiceMock {

  constructor() {
  }

  public getFullPermissions(): Observable<PermissionDetailed[]> {
    const permission: PermissionDetailed = new PermissionDetailed();
    permission.id = 'id';
    permission.description = 'desc';
    permission.name = 'name';
    return of([permission]);
  }

  public getPermissionById(id: string): Observable<PermissionDetailed> {
    return of(new PermissionDetailed());
  }

  public loadFunctionalAreaOptions(): Observable<string[]> {
    return of(['One', 'Two']);
  }

  public refreshEndpointCache(): Observable<Boolean> {
    return of(true);
  }

  public createPermission(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return of(new PermissionDetailed());
  }

  public savePermissionInformation(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return of(new PermissionDetailed());
  }

  // Endpoints
  public savePermissionEndpoints(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return of(new PermissionDetailed());
  }

  public getEndpoints(): Observable<PermEndpoint[]> {
    const permEndpoint: PermEndpoint = new PermEndpoint();
    permEndpoint.id = 'testid';
    permEndpoint.businessMethod = 'business.method';
    permEndpoint.logMessage = '';
    permEndpoint.userMessage = '';
    return of([permEndpoint]);
  }

  public checkDuplicateEndpoint(businessMethod: string): Observable<boolean> {
    return of(false);
  }

  public createEndpoint(endpoint: PermEndpoint): Observable<PermEndpoint> {
    return of(new PermEndpoint());
  }

  public saveEndpoint(endpoint: PermEndpoint): Observable<PermEndpoint> {
    return of(new PermEndpoint());
  }

  public deleteEndpoint(endpoint: PermEndpoint): Observable<PermEndpoint> {
    return of(new PermEndpoint());
  }

  public getPermNamesByEndpoint(endpointName: string): Observable<string[]> {
    return of(['One', 'Two']);
  }

  public addEndpointFeatureFlag(featureFlagId: string, endpoint: PermEndpoint): Observable<PermEndpoint> {
    return of(new PermEndpoint());
  }

  public removeEndpointFeatureFlag(endpoint: PermEndpoint): Observable<PermEndpoint> {
    return of(new PermEndpoint());
  }

  // States
  public savePermissionStates(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return of(new PermissionDetailed());
  }

  public getStates(): Observable<PermState[]> {
    const permState: PermState = new PermState();
    permState.id = 'testid';
    permState.name = 'test.state';
    permState.functionalArea = 'Test';
    return of([permState]);
  }

  public checkDuplicateState(stateName: string): Observable<boolean> {
    return of(false);
  }

  public createState(state: PermState): Observable<PermState> {
    return of(new PermState());
  }

  public saveState(state: PermState): Observable<PermState> {
    return of(new PermState());
  }

  public deleteState(state: PermState): Observable<PermState> {
    return of(new PermState());
  }

  public getPermNamesByState(stateName: string): Observable<string[]> {
    return of(['One', 'Two']);
  }

  public addStateFeatureFlag(featureFlagId: string, state: PermState): Observable<PermState> {
    return of(new PermState());
  }

  public removeStateFeatureFlag(state: PermState): Observable<PermState> {
    return of(new PermState());
  }

  // Elements
  public savePermissionElements(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return of(new PermissionDetailed());
  }

  public getElements(): Observable<PermElement[]> {
    const permElement: PermElement = new PermElement();
    permElement.id = 'testid';
    permElement.name = 'test name';
    permElement.functionalArea = 'Test';
    return of([permElement]);
  }

  public checkDuplicateElement(elementName: string): Observable<boolean> {
    return of(false);
  }

  public createElement(element: PermElement): Observable<PermElement> {
    return of(new PermElement());
  }

  public saveElement(element: PermElement): Observable<PermElement> {
    return of(new PermElement());
  }

  public deleteElement(element: PermElement): Observable<PermElement> {
    return of(new PermElement());
  }

  public getPermNamesByElement(elementName: string): Observable<string[]> {
    return of(['One', 'Two']);
  }

  public addElementFeatureFlag(featureFlagId: string, element: PermElement): Observable<PermElement> {
    return of(new PermElement());
  }

  public removeElementFeatureFlag(element: PermElement): Observable<PermElement> {
    return of(new PermElement());
  }

  // Reports
  public savePermissionReports(permission: PermissionDetailed): Observable<PermissionDetailed> {
    return of(new PermissionDetailed());
  }

  public getReports(): Observable<PermReport[]> {
    const permReport: PermReport = new PermReport();
    permReport.id = 'testid';
    permReport.name = 'test name';
    permReport.functionalArea = 'Test';
    return of([permReport]);
  }

  public checkDuplicateReport(reportName: string): Observable<boolean> {
    return of(false);
  }

  public createReport(report: PermReport): Observable<PermReport> {
    return of(new PermReport());
  }

  public saveReport(report: PermReport): Observable<PermReport> {
    return of(new PermReport());
  }

  public deleteReport(report: PermReport): Observable<PermReport> {
    return of(new PermReport());
  }

  public getPermNamesByReport(reportName: string): Observable<string[]> {
    return of(['One', 'Two']);
  }

  public addReportFeatureFlag(featureFlagId: string, report: PermReport): Observable<PermReport> {
    return of(new PermReport());
  }

  public removeReportFeatureFlag(report: PermReport): Observable<PermReport> {
    return of(new PermReport());
  }
}
