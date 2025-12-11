import {Injectable} from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {HDataType} from '../../../models/hdatatype.model';
import {RoleRef} from '@lc-app-models';
import {HierData} from '../../../models/hier-data.model';

@Injectable({
  providedIn: 'root'
})
export class OrganizationHierDataRestApiService extends ApiService {

  private serviceName: String = 'Organization Hier Data API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private notificationService: NotificationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ORG_HIER_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public setHierDataRoleRefs(nodeId: string, dataType: HDataType, roleRefs: Array<RoleRef>) {
    return this.post(`setHierDataRoleRefs?nodeId=${nodeId}&dataType=${dataType.value}`, roleRefs);
  }

  public setHierDataRawValue(nodeId: string, dataType: HDataType, jsonValue: string) {
    return this.post(`setHierDataRawValue?nodeId=${nodeId}&dataType=${dataType.value}`, jsonValue);
  }

  public clearData(nodeId: string, dataType: HDataType) {
    return this.get(`clearData?nodeId=${nodeId}&dataType=${dataType.value}`);
  }

  public getHierData(nodeId: string, dataType: HDataType): Observable<HierData> {
    return this.get(`getHierData?nodeId=${nodeId}&dataType=${dataType.value}`);
  }

  public getHierDataRawValue(nodeId: string, dataType: HDataType): Observable<string> {
    return this.get(`getHierDataRawValue?nodeId=${nodeId}&dataType=${dataType.value}`);
  }

  public removeHierData(nodeId: string, dataType: HDataType) {
    return this.get(`removeHierData?nodeId=${nodeId}&dataType=${dataType.value}`);
  }

  public getHDataTypes(): Observable<Array<HDataType>> {
    return this.get('getHDataTypes');
  }
}
