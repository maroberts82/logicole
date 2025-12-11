import {DataType} from './data-type';

export interface LcColumnDefinition {
  fieldName: string;
  header?: string;
  dataType?: DataType;
  booleanFalse?: string;
  booleanTrue?: string;
}
