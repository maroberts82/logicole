import {Observable, of} from 'rxjs';
import {DmlssHost} from '../models/dmlss-host.model';

export class DmlssHostApiServiceMock {

  constructor() {
  }

  public getAllDmlssHosts(): Observable<DmlssHost[]> {
    return of();
  }

  public getDmlssHostById(id: string): Observable<DmlssHost> {
    return of();
  }

  public getOrgLabelsNotInDmlssHost(): Observable<string[]> {
    return of();
  }

  public deleteDmlssHost(id: string): Observable<boolean> {
    return of();
  }

  public saveDmlssHost(dmlssHost: DmlssHost): Observable<DmlssHost> {
    return of();
  }
}
