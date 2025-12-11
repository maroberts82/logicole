import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

@Pipe({
  name: 'fulfillmentActivitySearch',
  pure: false
})
export class FulfillmentActivitySearchPipe implements PipeTransform {

  constructor(private filterOn: FilterOnPipe){}

  public transform(activity: any[], field: any, searchText: string): any[] {
    if (!activity || activity.length === 0) {
      return [];
    }
    if (!searchText) {
      return activity;
    }
    searchText = searchText.toLowerCase();
    if (field == null || field === '') {
      return activity.filter(line => {
        let found = false;
        if (line.buyerRef.name.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (line.orderLineItemId.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (line.documentNumber.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (line.enterpriseProductIdentifier.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (line.productDescription.toLowerCase().includes(searchText)) {
          found = true;
        }
        return found;
      });
    } else {
      return this.filterOn.transform(activity, field, searchText);
    }
  }
}

