import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {ManufacturerDetail} from '../manufacturer/models/manufacturer-detail.model';
import {ManufacturerRef} from '../manufacturer/models/manufacturer-ref.model';
import {ManufacturerContact} from '../manufacturer/models/manufacturer-contact.model';

@Injectable()
export class AssetClassificationApiServiceMock {

  constructor() {
  }

  public aggregateSearchCommonModel(searchInput: SearchInput): Observable<any> {
    return of(null);
  }

  public aggregateSearchManufacturer(searchInput: SearchInput): Observable<any> {
    return of(null);
  }

  public aggregateSearchNomenclature(searchInput: SearchInput): Observable<any> {
    return of(null);
  }

  public getNomenclatureSearchResults(searchValue, filters: Array<any>, searchWithinResults: Array<string>): Observable<any> {
    return of([new Object()]);
  }

  public getManufacturerRecord(id: string): Observable<ManufacturerDetail> {
    return of(null);
  }

  public createManufacturer(manufacturer: ManufacturerDetail): Observable<ManufacturerDetail> {
    return of(null);
  }

  public saveManufacturerRecord(manufacturerSearch): Observable<ManufacturerDetail> {
    return of(null);
  }

  public getManufacturerRefsExcludingCurrentRecord(id: string): Observable<ManufacturerRef[]> {
    return of([]);
  }

  public getManufacturerContactTypes(): Observable<string[]> {
    return of([]);
  }

  public getManufacturerContactByType(manufacturerId: string, contactType: string): Observable<ManufacturerContact> {
    return of(new ManufacturerContact());
  }

  public getManufacturerContacts(manufacturerId: string): Observable<ManufacturerContact[]> {
    return of([]);
  }

}
