import {FieldConflict} from './field-conflict.model';
import {Item} from '../../models/item.model';
import {FieldUpdate} from './field-update.model';

export class ItemUpdateResult {
  public updatedSuccessfully: boolean;
  public updatedFieldCount: number;
  public errorMessage: string;
  public updatedFields: Array<FieldUpdate>;
  public updateConflicts: Array<FieldConflict>;
  public databaseItem: Item;
}
