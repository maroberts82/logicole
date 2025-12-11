import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';
import {CatalogItemSearchPipe} from './catalog-item-search.pipe';

@Pipe({
  name: 'cartSearch',
  pure: false
})
export class CartSearchPipe implements PipeTransform {

  constructor(private catalogItemSearch: CatalogItemSearchPipe, private filterOn: FilterOnPipe){}

  public transform(groups: any[], fields: any[], searchText: string): any[] {
    if (!groups || groups.length === 0) {
      return [];
    }
    if (!searchText) {
      return groups;
    }
    if (fields.length === 0) {
      return [];
    }
    searchText = searchText.toLowerCase();
    if (fields.length > 0) {
      return groups.filter(group => {
        let found = false;
        if ((this.catalogItemSearch.transform(group.items, fields, searchText)).length > 0) {
          found = true;
        }
        return found;
      });
    }
  }
}

