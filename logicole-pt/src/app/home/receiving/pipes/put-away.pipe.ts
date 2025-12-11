import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

@Pipe({
  name: 'putAwaySearch',
  pure: true
})
export class PutAwayPipe implements PipeTransform {

  constructor(private filterOn: FilterOnPipe){}

  public transform(items: any[], field: any, searchText: string): any[] {
    if (!items || items.length === 0) {
      return [];
    }
    if (!searchText) {
      return items;
    }
    searchText = searchText.toLowerCase();
    if (field == null || field === '') {
      return items.filter(item => {
        console.log(item);
        let found = false;
        if (item.itemDescription && item.itemDescription.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (item.createdDate !== undefined && item.createdDate !== null) {
          const tryDate: Date = new Date(item.createdDate);
          if (tryDate.toString().toLowerCase().includes(searchText)) {
            found = true;
          }
        }
        if (item.enterpriseProductIdentifier && item.enterpriseProductIdentifier.toLowerCase().includes(searchText)) {
          found = true;
        }
        return found;
      });
    } else {
      return this.filterOn.transform(items, field, searchText);
    }
  }

}
