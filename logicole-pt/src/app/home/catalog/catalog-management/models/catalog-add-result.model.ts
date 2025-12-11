import {Catalog} from '../../models/catalog.model';
import {Item} from '../../models/item.model';
import {CatalogItem} from '../../models/catalog-item.model';

export class CatalogAddResult {
  public addedSuccessfully: boolean;
  public catalogRecordItem: CatalogItem;
  public validationErrors: Array<string>;
}
