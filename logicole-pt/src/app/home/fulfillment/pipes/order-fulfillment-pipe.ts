import { Pipe, PipeTransform } from '@angular/core';
import { DueOutSearchPipe } from './dueout.pipe';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

@Pipe({
  name: 'fulfillmentSearch',
  pure: false
})
export class OrderFulfillmentSearchPipe implements PipeTransform {

  constructor(private dueOutSearch: DueOutSearchPipe, private filterOn: FilterOnPipe){}

  public transform(fulfillmentRecords: any[], field: any, searchText: string): any[] {
    if (!fulfillmentRecords || fulfillmentRecords.length === 0) {
      return [];
    }
    if (!searchText) {
      return fulfillmentRecords;
    }
    searchText = searchText.toLowerCase();
    if (field == null || field === '') {
      return fulfillmentRecords.filter(fulfillmentRecord => {
        let found = false;
        if (fulfillmentRecord.enterpriseProductIdentifier.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fulfillmentRecord.productDescription.toLowerCase().includes(searchText)) {
          found = true;
        }
        if ((this.dueOutSearch.transform(fulfillmentRecord.buyerGroups, field, searchText)).length > 0) {
          found = true;
        }
        return found;
      });
    } else {
      const out = this.filterOn.transform(fulfillmentRecords, field, searchText);
      for (let i = 0; i < fulfillmentRecords.length; i++){
        if ((this.filterOn.transform(fulfillmentRecords[i].buyerGroups, field, searchText)).length > 0) {
          if (out.indexOf(fulfillmentRecords[i]) === -1) {
            out.push(fulfillmentRecords[i]);
          }
        }
      }
      return out;
    }
  }
}

