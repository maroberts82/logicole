import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

@Pipe({
  name: 'dueOutSearch',
  pure: false
})
export class DueOutSearchPipe implements PipeTransform {

  constructor(private filterOn: FilterOnPipe){}

  public transform(dueOuts: any[], field: any, searchText: string): any[] {
    if (!dueOuts || dueOuts.length === 0) {
      return [];
    }
    if (!searchText) {
      return dueOuts;
    }
    searchText = searchText.toLowerCase();
    if (field == null || field === '') {
      return dueOuts.filter(dueOut => {
        let found = false;
        if (dueOut.buyerRef.name.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (dueOut.fulfillmentRef.documentNumber.toLowerCase().includes(searchText)) {
          found = true;
        }
        return found;
      });
    } else {
      return this.filterOn.transform(dueOuts, field, searchText);
    }
  }
}

