import {Observable, of} from 'rxjs';
import {CatalogImportData} from '../models/catalog-import-data.model';

export class ItemCatalogImportDataApiServiceMock {

  constructor() {
  }

  public getAllCatalogImportData(): Observable<Array<CatalogImportData>> {
    return of();
  }

  public getRequestDateList(): Observable<Array<Date>> {
    return of();
  }

  public getCatalogImportDataByRequestDate(requestDate: Date): Observable<Array<CatalogImportData>> {
    return of();
  }

  public getCatalogImportDataById(id: string): Observable<CatalogImportData> {
    return of();
  }

  public getCatalogImportDataByRequestId(requestId: string): Observable<Array<CatalogImportData>> {
    return of();
  }

  public updateCatalogImportData(catalogImportData: CatalogImportData): Observable<CatalogImportData> {
    return of();
  }

  public processCatalogImportDataIdList(idsToProcess: Array<string>): Observable<Array<CatalogImportData>> {
    return of();
  }
}
