import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {Observable} from 'rxjs';
import {DmlssSite} from '../models/site.module';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {Facility} from '../../../real-property/models/facility.model';

@Injectable()
export class PullFacilityRecordsApiService extends ApiService {

  private serviceName: String = 'Load DMLSS Facility Records API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private notificationService: NotificationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.REALPROPERTY_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getSites(): Observable<DmlssSite[]> {
    return this.get('../organization/getDmlssHostList');
  }

  public getDmlssFacilities(dodaac: string): Observable<DmlssSite[]> {
    return this.get('getDmlssFacilities?dodaac=' + dodaac);
  }

  public loadDmlssRealFacility(dodaac: string, facilityContent: string): Observable<Facility[]> {
    return this.get('loadFacilitiesFromDmlss?dodaac=' + dodaac + '&facilityMigrationContent=' + facilityContent) ;
  }

  public loadDmlssFacilityFromDmlss(dodaac: string, facilitySerial: string, facilityContent: string): Observable<Facility[]> {
    return this.get('loadDmlssFacilityFromDmlss?dodaac=' + dodaac + '&facilitySerial='
                            + facilitySerial + '&facilityMigrationContent=' + facilityContent) ;
  }

  public loadRoomFromDmlss(dodaac: string): Observable<string> {
    return this.get('../space/loadRoomFromDmlss?dodaac=' + dodaac);
  }
}
