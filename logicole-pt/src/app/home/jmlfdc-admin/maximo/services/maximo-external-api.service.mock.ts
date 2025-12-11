import {Observable, of} from 'rxjs';

export class MaximoExternalApiServiceMock {

  constructor() {
  }

  public submitWO(wo: string): Observable<string> {
    return of('excellent!');
  }

  public submitWOAsJson(wo: string): Observable<string> {
    return of('excellent!');
  }
}
