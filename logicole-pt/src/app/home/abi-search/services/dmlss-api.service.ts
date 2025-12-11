import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {LoaderService} from '../../../services/loader.service';
import {Injectable} from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {AuthenticationService} from '@lc-services/*';
import {DmlssInventoryRecord} from '../models/dmlss-inventory-record';
import {Observable} from 'rxjs';
import {DmlssServer} from '../../jmlfdc-admin/dmlss-live-data-management/models/dmlss-server.model';
import {DmlssServerConnectivityResult} from '../../jmlfdc-admin/dmlss-live-data-management/models/dmlss-server-connectivity-result.model';
import {DmlssFunctionConfiguration} from '../models/dmlss-function-configuration.model';
import {DmlssServerFunction} from '../../jmlfdc-admin/dmlss-live-data-management/models/dmlss-server-function.model';
import {DmlssFunctionDefinition} from '../../jmlfdc-admin/dmlss-live-data-management/models/dmlss-function-definition.model';
import {DmlssServerFunctionConfiguration} from '../models/dmlss-server-function-configuration.model';
import {DmlssFunction} from '../../jmlfdc-admin/dmlss-live-data-management/models/dmlss-function.model';
import {DmlssFunctionRecurrenceStatus} from '../models/dmlss-function-recurrence-status.model';

@Injectable()
export class DmlssApiService extends ApiService {
  private serviceName: string = 'DmlssApiService';

  constructor(logger: LoggerService, http: HttpClient, authenticationService: AuthenticationService, protected loaderService: LoaderService) {
    super(ApiConstants.DMLSS_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }


  // region Dmlss Server Function Configuration
  public setAllowDmlssServerFunction(dmlssServerId: String, dmlssFunctionId: String, isAllowed: boolean): Observable<DmlssServerFunctionConfiguration>{
    return this.get('setAllowDmlssServerFunction?dmlssServerId=' + dmlssServerId + '&dmlssFunctionId=' + dmlssFunctionId + '&isAllowed=' + isAllowed);
  }

  public saveDmlssServerFunctionConfiguration(dmlssServerId: String, dmlssServerFunction: DmlssServerFunction): Observable<DmlssServerFunctionConfiguration>{
    return this.post('saveDmlssServerFunctionConfiguration?dmlssServerId=' + dmlssServerId, dmlssServerFunction);
  }

  public setAllowAllDmlssServerFunction(dmlssFunctionId: String, isAllowed: boolean): Observable<DmlssServer[]>{
    return this.get('setAllowAllDmlssServerFunction?dmlssFunctionId=' + dmlssFunctionId + '&isAllowed=' + isAllowed);
  }

  public executeDmlssFunction(dmlssFunctionId: String): Observable<string> {
    return this.get('executeDmlssFunction?dmlssFunctionId=' + dmlssFunctionId);
  }


  public getDmlssFunction(dmlssFunctionDefinition: DmlssFunctionDefinition) {
    return this.get('getDmlssFunction?dmlssFunctionId=' + dmlssFunctionDefinition);
  }
  // endregion



  public getAllDmlssServers(): Observable<Array<DmlssServer>> {
    return this.get('getAllDmlssServers');
  }

  public saveDmlssServer(dmlssServer: DmlssServer): Observable<DmlssServer> {
    return this.post('saveDmlssServer', dmlssServer);
  }

  public deleteDmlssServer(id: string): Observable<boolean> {
    return this.get('deleteDmlssServer?id=' + id);
  }

  public setAllowCriticalItemInventory(id: string, allowCriticalItemInventory: boolean): Observable<DmlssServer> {
    return this.get('setAllowCriticalItemInventory?id=' + id + '&allowCriticalItemInventory=' + allowCriticalItemInventory);
  }

  public setAllowCriticalItemInventoryPull(allowCriticalItemInventoryPull: boolean): Observable<DmlssFunctionConfiguration> {
    return this.get('setAllowCriticalItemInventoryPull?allowCriticalItemInventoryPull=' + allowCriticalItemInventoryPull);
  }

  public setAllowCriticalItemInventoryAll(allowCriticalItemInventory: boolean): Observable<Array<DmlssServer>> {
    return this.get('setAllowCriticalItemInventoryAll?allowCriticalItemInventory=' + allowCriticalItemInventory);
  }

  public checkDmlssServerConnectivity(id: string): Observable<DmlssServerConnectivityResult> {
    return this.get('checkDmlssServerConnectivity?id=' + id);
  }

  public clearCriticalItemInventoryRecords(id: string): Observable<void> {
    return this.get('clearCriticalItemInventoryRecords?dmlssServerId=' + id);
  }

  public checkAllDmlssServersConnectivity(): Observable<Array<DmlssServerConnectivityResult>> {
    return this.get('checkAllDmlssServersConnectivity');
  }

  public getCriticalItemInventoryPullConfiguration() {
    return this.get('getCriticalItemInventoryPullConfiguration');
  }

  public getEquipmentRecordPullConfiguration() {
    return this.get('getEquipmentRecordPullConfiguration');
  }

}
