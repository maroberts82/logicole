import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

@Pipe({
    name: 'incomingItemSearch',
    pure: true
})
export class IncomingItemSearchPipe implements PipeTransform {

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
            if (item.id.includes(searchText)) {
              found = true;
            }
            if (item.dueIn.offer.product.shortItemDescription.toLowerCase().includes(searchText)) {
              found = true;
            }
            if (item.dueIn.createdDate !== undefined && item.dueIn.createdDate !== null) {
              const tryDate: Date = new Date(item.dueIn.createdDate);
              if (tryDate.toString().toLowerCase().includes(searchText)) {
                found = true;
              }
            }
            // if (item.createdDate.toString().toLowerCase().includes(searchText)){
            //     found = true;
            // }
            if (item.dueIn.orderItemLineId && item.dueIn.orderItemLineId.toLowerCase().includes(searchText)) {
              found = true;
            }
            if (item.dueIn.createdBy && item.dueIn.createdBy.toLowerCase().includes(searchText)) {
              found = true;
            }
            if (item.dueIn.offer && item.dueIn.offer.sellerName && item.dueIn.offer.sellerName.toLowerCase().includes(searchText)) {
              found = true;
            }
            if (item.dueIn.callNumber && item.dueIn.callNumber.toLowerCase().includes(searchText)) {
              found = true;
            }
            if (item.dueIn.contractNumber && item.dueIn.contractNumber.toLowerCase().includes(searchText)) {
              found = true;
            }
            if (item.dueIn.documentNumber && item.dueIn.documentNumber.toLowerCase().includes(searchText)) {
              found = true;
            }
            return found;
          });
        } else {
          return this.filterOn.transform(items, field, searchText);
        }
    }

}
