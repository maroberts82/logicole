import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {SearchInput} from '../../../../models/search-input.model';
import {Observable} from 'rxjs';
import {Item} from '../../models/item.model';
import {ItemUpdateRequest} from '../models/item-update-request.model';
import {ItemUpdateResult} from '../models/item-update-result.model';
import {ChangeHistory} from '../../models/update/change-history.model';
import {SuggestedItem} from '../../models/suggested-item.model';
import {NomenclatureRef} from '../../../asset/classification/nomenclature/models/nomenclature-ref.model';


@Injectable(
  {providedIn: 'root'}
)
export class ItemApiService extends ApiService{

  constructor(notificationService: NotificationService,
              logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService,
              ) {
    super(ApiConstants.ABI_ITEM_API, logger, http, authenticationService, loaderService);
  }

  public updateItem(item: Item): Observable<Item> {
    return this.post('saveItem', item);
  }

  public getItemSearchResultsAndAggregations(searchInput: SearchInput) {
    return this.post('getItemSearchResults', searchInput);
  }

  public getItemCommodityResults(searchText: string): Observable<Array<any>> {
    return this.post( 'getItemCommodityResults', searchText );
  }

  public getItemProductGroupResults(searchText: string): Observable<Array<any>> {
    return this.post( 'getItemProductGroupResults', searchText );
  }

  public getItemProductSubstituteGroupResults(searchText: string): Observable<Array<any>> {
    return this.post( 'getItemProductSubstituteGroupResults', searchText );
  }

  public getItemDetails(searchInput: string): Observable<Item> {
    return this.get('getItemById?id=' + searchInput);
  }

  public getProvisionalEPI(manufacturerName: string, manufacturerPartNumber: string): Observable<string> {
    return this.getText( 'getProvisionalEPI?manufacturerName=' + manufacturerName + '&manufacturerPartNumber=' + manufacturerPartNumber);
  }

  public getAllHistoryRecords(changedRecordId: string): Observable<Array<ChangeHistory>> {
    return this.get( 'getAllHistoryRecords?changedRecordId=' + changedRecordId);
  }

  public findMmcItems(manufacturerName: string, manufacturerCatalogNumber: string, ndc: string): Observable<Array<Item>> {
    return this.get( 'findMmcItems?manufacturerName=' + manufacturerName + '&manufacturerCatalogNumber=' + manufacturerCatalogNumber + '&ndc=' + ndc);
  }

  public findExistingItems(manufacturerName: string, manufacturerCatalogNumber: string, ndc: string): Observable<Array<SuggestedItem>> {
    return this.get( 'findExistingItems?manufacturerName=' + manufacturerName + '&manufacturerCatalogNumber=' + manufacturerCatalogNumber + '&ndc=' + ndc);
  }

  public updateBasicProductInformation(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.post('updateBasicProductInformation', itemUpdateRequest);
  }

  public updateDescriptiveAttributes(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.post('updateDescriptiveAttributes', itemUpdateRequest);
  }

  public updateClinicalAttributes(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.post('updateClinicalAttributes', itemUpdateRequest);
  }

  public updatePackagingAttributes(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.post('updatePackagingAttributes', itemUpdateRequest);
  }

  public updateProductDocumentation(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.post('updateProductDocumentation', itemUpdateRequest);
  }

  public getNomenclatureList (): Observable<Array<NomenclatureRef>> {
    return this.get('getNomenclatureList');
  }

  public updateEquipmentAttributes(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.post('updateEquipmentAttributes', itemUpdateRequest);
  }

}

