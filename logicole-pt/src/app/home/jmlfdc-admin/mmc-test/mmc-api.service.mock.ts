import {Observable, of} from 'rxjs';

export class MmcApiServiceMock {
  private serviceName: string = 'AbiProductService';

  constructor() {}

  public getMmcItems(
    customerId: string,
    manufacturerName: string,
    manufacturerCatalogNumber: string,
    itemNumber: string,
    ndc: string,
    itemDescription: string,
    pvon: string,
    ecatItemId: string

  ): Observable<any> {
    return of();
   }
}
