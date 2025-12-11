import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {Observable} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {ManufacturerRef} from '../manufacturer/models/manufacturer-ref.model';
import {ManufacturerDetail} from '../manufacturer/models/manufacturer-detail.model';
import {Note} from '@lc-app-models';
import {ManufacturerContact} from '../manufacturer/models/manufacturer-contact.model';

@Injectable()
export class AssetClassificationApiService extends ApiService {

  constructor(authenticationService: AuthenticationService,
              http: HttpClient,
              loaderService: LoaderService,
              logger: LoggerService) {
    super(ApiConstants.ASSET_CLASSIFICATION_API, logger, http, authenticationService, loaderService);
  }

  public getNomenclatureSearchResults(searchValue, filters: Array<any>, searchWithinResults: Array<string>): Observable<any> {
    return this.get('getNomenclatureSearchResults?searchCriteria=' + searchValue);
  }

  public aggregateSearchCommonModel(searchInput: SearchInput): Observable<any> {
    return this.post('getCommonModelSearchResults', searchInput);
  }

  public aggregateSearchManufacturer(searchInput: SearchInput): Observable<any> {
    return this.post('getManufacturerSearchResults', searchInput);
  }

  public aggregateSearchNomenclature(searchInput: SearchInput): Observable<any> {
    return this.post('getNomenclatureSearchResults', searchInput);
  }

  public getNomenclatureById(id: string): Observable<any> {
    return this.get('getNomenclatureById=' + id);
  }

  public getManufacturerRecord(id: string): Observable<ManufacturerDetail> {
    return this.get(`getManufacturerById?id=${id}`);
  }

  public createManufacturer(manufacturer: ManufacturerDetail): Observable<ManufacturerDetail> {
    return this.post(`createManufacturer`, manufacturer);
  }

  public saveManufacturerRecord(manufacturerSearch): Observable<ManufacturerDetail> {
    return this.post(`updateManufacturer`, manufacturerSearch);
  }

  public getManufacturerRefsExcludingCurrentRecord(id: string): Observable<ManufacturerRef[]> {
    return this.get(`getManufacturerRefsExcludingCurrentRecord?id=${id}`);
  }

  public setManufacturerIsActive(id: string, isActive: boolean): Observable<ManufacturerDetail> {
    return this.get(`setManufacturerIsActive?id=${id}&isActive=${isActive}`);
  }

  public getManufacturerContacts(manufacturerId: string): Observable<ManufacturerContact[]> {
    return this.get(`getManufacturerContacts?manufacturerId=${manufacturerId}`);
  }

  public saveManufacturerContact(manufacturerId: string, contact: ManufacturerContact): Observable<ManufacturerContact> {
    contact.manufacturerId = manufacturerId;
    return this.post('saveManufacturerContact', contact);
  }

  public getManufacturerContactTypes(): Observable<string[]> {
    return this.get('getManufacturerContactTypes');
  }

  public removeManufacturerContact(manufacturerContactId: string): Observable<boolean> {
    return this.get(`removeManufacturerContact?manufacturerContactId=${manufacturerContactId}`);
  }

  public saveManufacturerContactNote(contactId: string, note: Note): Observable<ManufacturerContact> {
    return this.post(`saveManufacturerContactNote?id=${contactId}`, note);
  }

  public removeManufacturerContactNote(contactId: string, note: Note): Observable<ManufacturerContact> {
    return this.post(`removeManufacturerContactNote?id=${contactId}`, note);
  }

}
