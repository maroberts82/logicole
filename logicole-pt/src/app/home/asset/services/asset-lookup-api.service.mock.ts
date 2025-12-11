import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {AuthoritativeSpaceEquipmentCriteria} from '../asset-management-lookup/models/authoritative-space-equipment-criteria';
import {SpaceEquipmentCriteria} from '../asset-management-lookup/models/space-equipment-criteria';
import {MilitaryStandard1691Summary} from '../asset-management-lookup/models/military-standard-1691-summary';
import {MilitaryStandard1691} from '../asset-management-lookup/models/military-standard-1691';


@Injectable()
export class AssetLookupApiServiceMock {

  constructor() {
  }

  public getAllAuthoritativeSpaceEquipmentCriteria(): Observable<AuthoritativeSpaceEquipmentCriteria[]> {
    return of([]);
  }

  public getAllSpaceEquipmentCriteria(): Observable<SpaceEquipmentCriteria[]> {
    return of([]);
  }

  public addSpaceEquipmentCriteria(sec: SpaceEquipmentCriteria): Observable<SpaceEquipmentCriteria> {
    return of(new SpaceEquipmentCriteria());
  }

  public updateSpaceEquipmentCriteria(sec: SpaceEquipmentCriteria): Observable<SpaceEquipmentCriteria> {
    return of(new SpaceEquipmentCriteria());
  }

  public deleteSpaceEquipmentCriteria(secId: string): Observable<void> {
    return of();
  }

  public getAllMilitaryStandard1691(): Observable<MilitaryStandard1691Summary[]> {
    return of([]);
  }

  public getMilitaryStandard1691ById(id: string): Observable<MilitaryStandard1691> {
    return of(new MilitaryStandard1691());
  }

}
