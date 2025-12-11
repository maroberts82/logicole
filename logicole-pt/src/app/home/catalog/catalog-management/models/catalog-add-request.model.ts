import {Catalog} from '../../models/catalog.model';
import {Item} from '../../models/item.model';

export class CatalogAddRequest {
  public newCatalogRecord: Catalog;
  public newCatalogRecordItem: Item;
}
