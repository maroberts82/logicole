import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'catalogItemOfferSearch',
  pure: true
})
export class CatalogItemOfferSearchPipe implements PipeTransform {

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
      if (item.itemRef.shortItemDescription.toLowerCase().includes(searchText)){
        found = true;
      }
      if (item.sellerRef.sellerName.toLowerCase().includes(searchText)){
        found = true;
      }
      if (item.itemRef.manufacturer.toLowerCase().includes(searchText)){
        found = true;
      }
      return found;
    });
  }

}
