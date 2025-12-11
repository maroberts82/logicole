import {Catalog} from '../../models/catalog.model';
import {Item} from '../../models/item.model';
import {CatalogItem} from '../../models/catalog-item.model';

export class CatalogUpdateRequest {
  public initialCatalogItemRecord: CatalogItem;
  public updatedCatalogItemRecord: CatalogItem;
}
