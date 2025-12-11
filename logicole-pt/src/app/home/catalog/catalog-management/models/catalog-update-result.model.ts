import {Item} from '../../models/item.model';
import {Catalog} from '../../models/catalog.model';
import {FieldUpdate} from '../../item-management/models/field-update.model';
import {FieldConflict} from '../../item-management/models/field-conflict.model';
import {CatalogItem} from '../../models/catalog-item.model';

export class CatalogUpdateResult {
  public updatedSuccessfully: boolean;
  public updatedFieldCount: number;
  public errorMessage: string;
  public updatedFields: Array<FieldUpdate>;
  public updateConflicts: Array<FieldConflict>;
  public databaseCatalogItemRecord: CatalogItem;
}
