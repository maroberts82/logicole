import {Injectable} from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {CriticalCode} from '../models/critical-code.model';
import {DeferredCode} from '../models/deferred-code.model';
import {Observable} from 'rxjs';
import {OperationalStatus} from '../models/operational-status.model';
import {Scope} from '../models/scope.model';
import {EquipmentReportingCode} from '../models/equipment-reporting-code.model';
import {EquipmentReportingCodeRef} from '../models/equipment-reporting-code-ref.model';
import {AssociatedOrganizationRef} from '../models/associated-organization-ref.model';
import {Managed} from '../models/managed.model';
import {CommingledCode} from '../models/commingled-code.model';
import {OrganizationRef} from '@lc-app-models';

@Injectable(
  {providedIn: 'root'}
)

export class AssemblageLookupApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSEMBLAGE_LOOKUP_API, logger, http, authenticationService, loaderService);
  }

  public getCommingledCodes(): Observable<CommingledCode[]> {
    return this.get('getCommingledCodes');
  }

  public getCriticalCodes(): Observable<CriticalCode[]> {
    return this.get('getCriticalCodes');
  }

  public createCriticalCode(criticalCode: CriticalCode): Observable<CriticalCode[]> {
    return this.post('createCriticalCode', criticalCode);
  }

  public updateCriticalCode(criticalCode: CriticalCode): Observable<CriticalCode[]> {
    return this.post('updateCriticalCode', criticalCode);
  }

  public deleteCriticalCode(criticalCode: CriticalCode): Observable<CriticalCode[]> {
    return this.post('deleteCriticalCode', criticalCode);
  }

  public getDeferredCodes(): Observable<DeferredCode[]> {
    return this.get('getDeferredCodes');
  }

  public createDeferredCode(deferredCode: DeferredCode): Observable<DeferredCode[]> {
    return this.post('createDeferredCode', deferredCode);
  }

  public updateDeferredCode(deferredCode: DeferredCode): Observable<DeferredCode[]> {
    return this.post('updateDeferredCode', deferredCode);
  }

  public deleteDeferredCode(deferredCode: DeferredCode): Observable<DeferredCode[]> {
    return this.post('deleteDeferredCode', deferredCode);
  }

  public getOperationalStatuses(): Observable<Array<OperationalStatus>> {
    return this.get('getOperationalStatuses');
  }

  public getEquipmentReportingCodes(): Observable<Array<EquipmentReportingCodeRef>> {
    return this.get('getEquipmentReportingCodes');
  }

  public getScopes(): Observable<Array<Scope>> {
    return this.get('getScopes');
  }

  public getEquipmentReportingCodesAll(): Observable<EquipmentReportingCode[]> {
    return this.get('getEquipmentReportingCodesAll');
  }

  public createEquipmentReportingCode(equipmentReportingCode: EquipmentReportingCode): Observable<EquipmentReportingCode[]> {
    return this.post('createEquipmentReportingCode', equipmentReportingCode);
  }

  public updateEquipmentReportingCode(equipmentReportingCode: EquipmentReportingCode): Observable<EquipmentReportingCode[]> {
    return this.post('updateEquipmentReportingCode', equipmentReportingCode);
  }

  public deleteEquipmentReportingCode(equipmentReportingCode: EquipmentReportingCode): Observable<EquipmentReportingCode[]> {
    return this.post('deleteEquipmentReportingCode', equipmentReportingCode);
  }

  public getManaged(): Observable<Array<Managed>> {
    return this.get('getManaged');
  }

  public getAssociatedOrganizationRefByCode(associatedOrganizationCode: String): Observable<AssociatedOrganizationRef> {
    return this.get(`getAssociatedOrganizationRefByCode?associatedOrganizationCode=${associatedOrganizationCode}`);
  }

  public getAssociatedOrganizationRefs(): Observable<Array<AssociatedOrganizationRef>> {
    return this.get('getAssociatedOrganizationRefs');
  }

  public getOrganizationRefByAgencyAndType(targetTypeName: String): Observable<Array<OrganizationRef>> {
    return this.get(`getOrganizationRefByAgencyAndType?targetTypeName=${targetTypeName}`);
  }

  public getAllowanceStandardManagerInformation(name: String): Observable<Array<string>>{
    return this.get(`getAllowanceStandardManagerInformation?name=${name}`);
  }
  public createCommingledCode(CommingledCode: CommingledCode): Observable<CommingledCode[]> {
    return this.post('createCommingledCode', CommingledCode);
  }

  public updateCommingledCode(CommingledCode: CommingledCode): Observable<CommingledCode[]> {
    return this.post('updateCommingledCode', CommingledCode);
  }

  public deleteCommingledCode(CommingledCode: CommingledCode): Observable<CommingledCode[]> {
    return this.post('deleteCommingledCode', CommingledCode);
  }

  public getStratificationRefs() {
    return this.get('getStratificationRefs');
  }

}
