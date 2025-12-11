import {DataType} from './data-type';

export interface DataField {
  label: string;
  name: string;
  dataType?: DataType;
  booleanFalse?: string;
  booleanTrue?: string;
  filterable?: boolean;
  sortable?: boolean;
  exportable?: boolean;
  tableViewable?: boolean;
  clickCallback?: Function;
  title?: string;
}
