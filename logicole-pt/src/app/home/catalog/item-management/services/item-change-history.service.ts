import { Injectable } from '@angular/core';
import {ItemChangeHistoryApiService} from './item-change-history-api.service';

@Injectable(
  {providedIn: 'root'}
)
export class ItemChangeHistoryService {

  constructor(private itemChangeHistoryApiService: ItemChangeHistoryApiService) {

  }

  public getAllHistoryRecords(changedRecordId: string){
    return this.itemChangeHistoryApiService.getAllHistoryRecords(changedRecordId);
  }
}
