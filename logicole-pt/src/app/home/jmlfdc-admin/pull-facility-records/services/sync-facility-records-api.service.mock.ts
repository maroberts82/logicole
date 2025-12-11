import {Observable, of} from 'rxjs';
import {DmlssSite} from '../models/site.module';
import {Facility} from '../../../real-property/models/facility.model';
import {FacilityDmlssSync} from '../../../real-property/models/facility-dmlss-sync.model';

export class SyncFacilityRecordsApiServiceMock {
  constructor() {}

  public createFacilityInDmlss(dodaac: string, facility: Facility): Observable<Facility> {
    return of();
  }

  public updateFacilityInDmlss(dodaac: string, facility: Facility): Observable<Facility> {
    return of();
  }

  public getFailedFacilitiesToDmlssSync(): Observable<FacilityDmlssSync[]> {
    return of();
  }

  public reSyncFacilityToDmlss(id: string): Observable<Facility> {
    return of();
  }
}
