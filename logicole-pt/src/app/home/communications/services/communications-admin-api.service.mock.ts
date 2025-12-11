import {Observable, of} from 'rxjs';
import {ResponseDisplayRecord} from '../models/response-display-record.model';

export class CommunicationsAdminApiServiceMock {

  constructor() {
  }

  public getResponseDisplayRecords(): Observable<[ResponseDisplayRecord]> {
    return of([new ResponseDisplayRecord()]);
  }

  public dismissResponseAuditRecord(responseDisplayRecord: ResponseDisplayRecord): Observable<ResponseDisplayRecord> {
    return of();
  }

  public getRequestTypes(): Observable<Array<string>> {
    return of(new Array<string>());
  }

  public getRequestSubtypes(): Observable<Array<string>> {
    return of(new Array<string>());
  }

}
