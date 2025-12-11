import {Injectable} from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {Observable} from 'rxjs';
import {ResponseDisplayRecord} from '../models/response-display-record.model';
import {tap} from 'rxjs/operators';
import {UtilService} from '../../../services/util.service';

@Injectable({
  providedIn: 'root'
})
export class CommunicationsAdminApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private notificationService: NotificationService,
              protected loaderService: LoaderService,
              private utilService: UtilService) {
    super(ApiConstants.COMMUNICATIONS_ADMIN_API, logger, http, authenticationService, loaderService);
  }


  public getResponseDisplayRecords(startDate: Date, endDate: Date,
    type: string, subtype: string): Observable<[ResponseDisplayRecord]> {
    return this.get(`getResponseDisplayList?startDate=${startDate}&endDate=${endDate}&type=${type}&subtype=${subtype}`).pipe(
      tap(responseDisplayRecords => {
        let recordId = 1;
        responseDisplayRecords.forEach(record => {
          record.id =  this.utilService.convertToPaddedString(recordId++, 6, '0');
        });
      }, (errResponse: any) => {
        this.notificationService.errorMsg('Error retrieving Response Records');
      })
    );

  }

  public dismissResponseAuditRecord(responseDisplayRecord: ResponseDisplayRecord): Observable<ResponseDisplayRecord> {
    return this.post(`dismissResponseAuditRecord`, responseDisplayRecord);
  }

  public getRequestTypes(): Observable<Array<string>> {
    return this.get(`getRequestTypes`);
  }

  public getRequestSubtypes(): Observable<Array<string>> {
    return this.get(`getRequestSubtypes`);
  }

}
