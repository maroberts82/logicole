import { Injectable } from '@angular/core';
import {CatalogChangeHistoryApiService} from './catalog-change-history-api.service';

@Injectable(
  {providedIn: 'root'}
)
export class CatalogChangeHistoryService {

  constructor(private catalogChangeHistoryApiService: CatalogChangeHistoryApiService) {

  }

  public getAllHistoryRecords(changedRecordId: string){
    return this.catalogChangeHistoryApiService.getAllHistoryRecords(changedRecordId);
  }
}
