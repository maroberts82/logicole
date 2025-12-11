import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';

@Injectable()
export class ManufacturerSearchServiceMock {

  constructor() {
  }

  public getManufacturerSearchResults(searchValue, filters: Array<any>, searchWithinResults: Array<string>): Observable<any> {
    return of([new Object()]);
  }

  public getManufacturerRecord(id: string): Observable<any> {
    return of([new Object()]);
  }
}
