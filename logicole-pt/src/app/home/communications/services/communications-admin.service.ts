import {Injectable} from '@angular/core';
import {ResponseDisplayRecord} from '../models/response-display-record.model';
import {Observable} from 'rxjs';
import {CommunicationsAdminApiService} from './communications-admin-api.service';

@Injectable({
  providedIn: 'root'
})
export class CommunicationsAdminService {

  private _currentResponseDisplayRecord: ResponseDisplayRecord;

  private _currentResponseDisplayRecordMap: Map<number, ResponseDisplayRecord>;

  public get currentResponseDisplayRecord(): ResponseDisplayRecord {
    return this._currentResponseDisplayRecord;
  }

  public set currentResponseDisplayRecord(record: ResponseDisplayRecord) {
    this._currentResponseDisplayRecord = record;
  }

  get currentResponseDisplayRecordMap(): Map<number, ResponseDisplayRecord> {
    return this._currentResponseDisplayRecordMap;
  }

  set currentResponseDisplayRecordMap(value: Map<number, ResponseDisplayRecord>) {
    this._currentResponseDisplayRecordMap = value;
  }

  public getRequestTypes(): Observable<Array<string>> {
    return this.communicationsAdminApiService.getRequestTypes();
  }

  public getRequestSubtypes(): Observable<Array<string>> {
    return this.communicationsAdminApiService.getRequestSubtypes();
  }

  constructor(private communicationsAdminApiService: CommunicationsAdminApiService) { }


}
