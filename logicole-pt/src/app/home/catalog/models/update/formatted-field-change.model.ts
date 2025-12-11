import {FieldValue} from '../../item-management/models/field-value.model';

export class FormattedFieldChange {
  public fieldName: string;
  public initialValues: Array<FieldValue> = [];
  public updatedValues: Array<FieldValue> = [];
}
