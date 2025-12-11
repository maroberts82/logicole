import {SearchInput} from '../../../models/search-input.model';
import {DmlssInventoryRecord} from '../models/dmlss-inventory-record';
import {Observable, of} from 'rxjs';
import {DmlssServer} from '../../jmlfdc-admin/dmlss-live-data-management/models/dmlss-server.model';
import {DmlssFunction} from '../../jmlfdc-admin/dmlss-live-data-management/models/dmlss-function.model';

export class DmlssApiServiceMock {

  constructor() {
  }



  public initiateSingleDmlssInventoryRecordPull(): Observable<string> {
    return of('');
  }

  public startRecurringDmlssInventoryRecordPull(): Observable<string> {
    return of('');
  }

  public stopRecurringDmlssInventoryRecordPull(): Observable<string> {
    return of('');
  }

  public setRecurringDmlssInventoryRecordPullFrequency(frequencyInMinutes: number): Observable<number> {
    return of(0);
  }

  public getDmlssFunction(dmlssFunctionDefinition) {
    return of(new DmlssFunction());
  }

  public getAllDmlssFunctions(): Observable<Array<DmlssFunction>>{
    return of([]);
  }

  public getAllDmlssServers(): Observable<Array<DmlssServer>> {
    return of([]);
  }

  public saveDmlssServer(dmlssServer: DmlssServer): Observable<DmlssServer> {
    return of(new DmlssServer());
  }

  public deleteDmlssServer(id: string): Observable<boolean> {
    return of(true);
  }

  public setAllowCriticalItemInventory(id: string, allowCriticalItemInventory: boolean): Observable<DmlssServer> {
    return of(new DmlssServer());
  }

  public setAllowCriticalItemInventoryAll(allowCriticalItemInventory: boolean): Observable<Array<DmlssServer>> {
    return of([]);
  }
}
