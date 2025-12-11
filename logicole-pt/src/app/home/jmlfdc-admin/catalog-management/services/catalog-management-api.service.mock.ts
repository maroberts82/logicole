import {Observable, of} from 'rxjs';

export class CatalogManagementApiServiceMock {
  constructor() {}

  public loadCatalogItems(dodaac: string): Observable<any> {
    return of();
  }
}
