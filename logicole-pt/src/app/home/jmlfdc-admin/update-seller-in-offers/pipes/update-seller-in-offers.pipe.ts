import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';

@Pipe({
    name: 'updateSellerInOffers',
    pure: true
})
export class UpdateSellerInOffersPipe implements PipeTransform {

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
                let found = false;
                if (item.name && item.name.toLowerCase().includes(searchText)){
                    found = true;
                }
                if (item.sellerType.toLowerCase().includes(searchText)){
                    found = true;
                }
                return found;
            });
        } else {
            return this.filterOn.transform(items, field, searchText);
        }
    }

}
