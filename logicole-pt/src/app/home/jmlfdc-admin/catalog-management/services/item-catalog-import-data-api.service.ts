import { Injectable } from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {CatalogImportData} from '../models/catalog-import-data.model';
import {ItemTaskRequest} from "../models/item-task-request.model";

@Injectable({
  providedIn: 'root'
})
export class ItemCatalogImportDataApiService extends ApiService {

  private serviceName: string = 'ItemCatalogImportDataApiService';

  constructor(authenticationService: AuthenticationService, http: HttpClient,
              logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.CATALOG_ITEM_IMPORT_DATA_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAllCatalogImportData(): Observable<Array<CatalogImportData>> {
    return this.get('/getAllCatalogImportData');
  }

  public getRequestDateList(): Observable<Array<Date>> {
    return this.get('/getRequestDateList');
  }

  public getCatalogImportDataByRequestDate(requestDate: Date): Observable<Array<CatalogImportData>> {
    return this.get('/getCatalogImportDataByRequestDate?requestDate=' + requestDate);
  }

  public getCatalogImportDataById(id: string): Observable<CatalogImportData> {
    return this.get('/getCatalogImportDataById?id=' + id);
  }

  public getCatalogImportDataByRequestId(requestId: string): Observable<Array<CatalogImportData>> {
    return this.get('/getCatalogImportDataByRequestId?requestId=' + requestId);
  }

  public updateCatalogImportData(catalogImportData: CatalogImportData): Observable<CatalogImportData> {
    return this.post('/updateCatalogImportData', catalogImportData);
  }

  public processCatalogImportDataIdList(idsToProcess: Array<string>): Observable<Array<CatalogImportData>> {
    return this.post('/processCatalogImportDataIdList', idsToProcess);
  }

  public deleteSelectedCatalogImportData(catalogIdsToDelete: Array<string>): Observable<Array<CatalogImportData>> {
    return this.post('/deleteCatalogImportDataByIdList', catalogIdsToDelete);
  }
}
