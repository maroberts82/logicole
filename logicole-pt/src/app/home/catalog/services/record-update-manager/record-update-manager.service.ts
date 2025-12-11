import {Injectable} from '@angular/core';
import {ItemService} from '../../item-management/services/item.service';
import {CatalogService} from '../../catalog-management/services/catalog.service';
import {Item} from '../../models/item.model';

@Injectable(
  {providedIn: 'root'}
)
export class RecordUpdateManagerService {
  constructor(private itemService: ItemService,
              private catalogService: CatalogService) {

  }

  public processItemUpdate(updatedItem: Item) {
    this.itemService.selectedItem = updatedItem;
    this.catalogService.selectedCatalogItemRecord.item = updatedItem;
  }
}
