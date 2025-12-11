import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'buyerAccountSearch',
  pure: false
})
export class BuyerAccountSearchPipe implements PipeTransform {

  public transform(items: any[], searchText: string): any[] {
    if (!items || items.length === 0) {
      return [];
    }
    if (!searchText) {
      return items;
    }
    searchText = searchText.toLowerCase();
    return items.filter(item => {
      let found = false;
      if (item.id.toLowerCase().includes(searchText)){
        found = true;
      }
      if (item.sellerName.toLowerCase().includes(searchText)){
        found = true;
      }
      if (item.sellerTypeDescription.toLowerCase().includes(searchText)){
        found = true;
      }
      return found;
    });
  }

}
