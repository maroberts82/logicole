import {FilterField} from './filter-field';

export interface LcFilterSettings {
  placeholder?: string;
  fields?: string[]; // TODO remove
  filterFields?: FilterField[];
  ariaLabel?: string;
}
