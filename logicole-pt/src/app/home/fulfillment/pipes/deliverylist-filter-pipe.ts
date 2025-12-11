import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

@Pipe({
  name: 'deliverylistFilter',
  pure: false
})
export class DeliverylistFilterPipe implements PipeTransform {

  constructor(private filterOn: FilterOnPipe){}

  public transform(deliveryList: any[], field: any, searchText: string): any[] {
    if (!deliveryList || deliveryList.length === 0) {
      return [];
    }
    if (!searchText) {
      return deliveryList;
    }
    searchText = searchText.toLowerCase();
    if (field == null || field === '') {
      return deliveryList.filter(deliveryItem => {
        let found = false;
        if (deliveryItem.itemDescription.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (deliveryItem.itemId.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (deliveryItem.buyerRef.name.toLowerCase().includes(searchText)) {
          found = true;
        }
        return found;
      });
    } else {
      return this.filterOn.transform(deliveryList, field, searchText);
    }
  }
}

