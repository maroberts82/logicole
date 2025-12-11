import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

@Pipe({
  name: 'catalogItemSearch',
  pure: false
})
export class CatalogItemSearchPipe implements PipeTransform {

  constructor(private filterOn: FilterOnPipe){}

  public transform(items: any[], fields: any[], searchText: string): any[] {
    if (!items || items.length === 0) {
      return [];
    }
    if (!searchText) {
      return items;
    }
    if (fields.length === 0) {
      return [];
    }
    searchText = searchText.toLowerCase();
    if (fields.length > 0) {
      let out = [];
      for (const field of fields) {
        out = out.concat(this.filterOn.transform(items, field, searchText));
      }
      return out;

     }
  }

}
