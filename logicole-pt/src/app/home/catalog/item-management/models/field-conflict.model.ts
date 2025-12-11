import {FieldValue} from './field-value.model';
import {FieldUpdate} from './field-update.model';

export class FieldConflict extends FieldUpdate {
  public databaseFieldValue: FieldValue;
}
