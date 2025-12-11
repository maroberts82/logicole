import {Observable, of} from 'rxjs';
import {DmlssSite} from '../models/site.module';
import {Facility} from '../../../real-property/models/facility.model';

export class PullFacilityRecordsApiServiceMock {

  constructor() {
  }

  public getSites(): Observable<DmlssSite[]> {
    return of();
  }

  public loadDmlssRealFacility(): Observable<Facility[]> {
    return of();
  }

  public loadRoomFromDmlss(): Observable<Facility[]> {
    return of();
  }
}
