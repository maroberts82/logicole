import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'buyerSearch',
  pure: false
})
export class BuyerSearchPipe implements PipeTransform {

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
      if (item.name.toLowerCase().includes(searchText)){
        found = true;
      }
      // if (item.sellerDesc.toLowerCase().includes(searchText)){
      //   found = true;
      // }
      if (item.sellerType.toLowerCase().includes(searchText)){
        found = true;
      }
      return found;
    });
  }

}
