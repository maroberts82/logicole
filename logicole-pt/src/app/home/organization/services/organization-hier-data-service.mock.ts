import {HDataType} from '../../../models/hdatatype.model';
import {RoleRef} from '@lc-app-models';
import { Observable, of } from 'rxjs';
import {HierData} from '../../../models/hier-data.model';

export class OrganizationHierDataServiceMock {



  public setHierDataRoleRefs(nodeId: string, dataType: HDataType, roleRefs: Array<RoleRef>){
    return of();
  }

  public setHierDataRawValue(nodeId: string, dataType: HDataType, jsonValue: string){
    return of();
  }

  public clearData(nodeId: string, dataType: HDataType){
    return of();
  }

  public getHierData(nodeId: string, dataType: HDataType): Observable<HierData>{
    return of();
  }

  public getHierDataRawValue(nodeId: string, dataType: HDataType): Observable<string>{
    return of();
  }

  public removeHierData(nodeId: string, dataType: HDataType){
    return of();
  }

  public getHDataTypes(): Observable<Array<HDataType>> {
    return of();
  }

}
