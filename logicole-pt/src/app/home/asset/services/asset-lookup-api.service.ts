import { Injectable } from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {SpaceEquipmentCriteria} from '../asset-management-lookup/models/space-equipment-criteria';
import {Observable} from 'rxjs';
import {AuthoritativeSpaceEquipmentCriteria} from '../asset-management-lookup/models/authoritative-space-equipment-criteria';
import {MilitaryStandard1691Summary} from '../asset-management-lookup/models/military-standard-1691-summary';
import {MilitaryStandard1691} from '../asset-management-lookup/models/military-standard-1691';

@Injectable({
  providedIn: 'root'
})
export class AssetLookupApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSET_LOOKUP_API, logger, http, authenticationService, loaderService);
  }

  public getAllAuthoritativeSpaceEquipmentCriteria(): Observable<AuthoritativeSpaceEquipmentCriteria[]> {
    return this.get('getAllAuthoritativeSpaceEquipmentCriteria');
  }

  public getAllSpaceEquipmentCriteria(): Observable<SpaceEquipmentCriteria[]> {
    return this.get('getAllSpaceEquipmentCriteria');
  }

  public addSpaceEquipmentCriteria(sec: SpaceEquipmentCriteria): Observable<SpaceEquipmentCriteria> {
    return this.post(`addSpaceEquipmentCriteria`, sec);
  }

  public updateSpaceEquipmentCriteria(sec: SpaceEquipmentCriteria): Observable<SpaceEquipmentCriteria> {
    return this.post(`updateSpaceEquipmentCriteria`, sec);
  }

  public deleteSpaceEquipmentCriteria(secId: string): Observable<void> {
    return this.post(`deleteSpaceEquipmentCriteria`, secId);
  }

  public getAllMilitaryStandard1691(): Observable<MilitaryStandard1691Summary[]> {
    return this.get('getAllMilitaryStandard1691');
  }

  public getMilitaryStandard1691ById(id: string): Observable<MilitaryStandard1691> {
    return this.get(`getMilitaryStandard1691ById?id=${id}`);
  }

  public getMilitaryStandard1691ByJsn(jsn: string): Observable<MilitaryStandard1691> {
    return this.get(`getMilitaryStandard1691ByJsn?jsn=${jsn}`);
  }

}
