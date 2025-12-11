import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {Observable} from 'rxjs';
import {Facility} from '../../../real-property/models/facility.model';
import {FacilityDmlssSync} from '../../../real-property/models/facility-dmlss-sync.model';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';

@Injectable()
export class SyncFacilityRecordsApiService extends ApiService {

  private serviceName: String = 'Sync Facility Records to DMLSS API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              public loaderService: LoaderService) {
    super(ApiConstants.FACILITY_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public createFacilityInDmlss(dodaac: string, facility): Observable<Facility> {
    return this.post('sendFacilityInDmlss?dodaac=' + dodaac + '&action=create', facility);
  }

  public updateFacilityInDmlss(dodaac: string, facility): Observable<Facility> {
    return this.post('sendFacilityInDmlss?dodaac=' + dodaac + '&action=update', facility);
  }

  public getFailedFacilitiesToDmlssSync(): Observable<FacilityDmlssSync[]> {
    return this.get('getFailedFacilitiesToDmlssSync');
  }

  public reSyncFacilityToDmlss(id: string): Observable<Facility> {
    return this.get('reSyncFacilityToDmlss?id=' + id);
  }
}
