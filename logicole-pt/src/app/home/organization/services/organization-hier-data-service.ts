import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {OrganizationHierDataRestApiService} from './organization-hier-data-api';
import {HDataType} from '../../../models/hdatatype.model';
import {RoleRef} from '@lc-app-models';
import {Observable} from 'rxjs';
import {HierData} from '../../../models/hier-data.model';

@Injectable({
  providedIn: 'root'
})
export class OrganizationHierDataService {
  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private organizationHierDataRestApiService: OrganizationHierDataRestApiService) {
  }

  public setHierDataRoleRefs(nodeId: string, dataType: HDataType, roleRefs: Array<RoleRef>){
    return this.organizationHierDataRestApiService.setHierDataRoleRefs(nodeId, dataType, roleRefs);
  }

  public setHierDataRawValue(nodeId: string, dataType: HDataType, jsonValue: string){
    return this.organizationHierDataRestApiService.setHierDataRawValue(nodeId, dataType, jsonValue);
  }

  public clearData(nodeId: string, dataType: HDataType){
    return this.organizationHierDataRestApiService.clearData(nodeId, dataType);
  }

  public getHierData(nodeId: string, dataType: HDataType): Observable<HierData>{
    return this.organizationHierDataRestApiService.getHierData(nodeId, dataType);
  }

  public getHierDataRawValue(nodeId: string, dataType: HDataType): Observable<string>{
    return this.organizationHierDataRestApiService.getHierDataRawValue(nodeId, dataType);
  }

  public removeHierData(nodeId: string, dataType: HDataType){
    return this.organizationHierDataRestApiService.removeHierData(nodeId, dataType);
  }

  public getHDataTypes(): Observable<Array<HDataType>> {
    return this.organizationHierDataRestApiService.getHDataTypes();
  }

}
