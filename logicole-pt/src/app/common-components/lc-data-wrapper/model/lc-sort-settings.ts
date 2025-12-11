import {LcSortByField} from '../../lc-sort-by/lc-sort-by-field.model';

export interface LcSortSettings {
  sortFields?: LcSortByField[];
  defaultSortField?: string;
  sortDirection?: string; // '' or '-'
  customSort?: (array: any[], field: string) => any[];
}
