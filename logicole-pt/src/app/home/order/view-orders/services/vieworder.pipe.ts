import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'viewOrdersSearch',
  pure: false
})
export class ViewOrdersSearchPipe implements PipeTransform {

  public transform(viewOrders: any[], searchText: string): any[] {
    if (!viewOrders || viewOrders.length === 0) {
      return [];
    }
    if (!searchText) {
      return viewOrders;
    }
    searchText = searchText.toLowerCase();
    return viewOrders.filter(order => {
      let found = false;
      // if (order.callNumber.toLowerCase().includes(searchText)){
      //   found = true;
      // }
      if (order.documentNumber.toLowerCase().includes(searchText)){
        found = true;
      }
      if (order.seller.name.toLowerCase().includes(searchText)){
        found = true;
      }
      // if (item.catalogItem.sellerName.toLowerCase().includes(searchText)){
      //   found = true;
      // }
      // if (item.catalogItem.sellerProductNumber.toLowerCase().includes(searchText)){
      //   found = true;
      // }
      // if ((item.catalogItem.ecatItemId == searchText)){
      //   found = true;
      // }
      // if (item.catalogItem.enterpriseProductIdentifier.toLowerCase().includes(searchText)){
      //   found = true;
      // }
      //
      // if (item.catalogItem.manufacturer.toLowerCase().includes(searchText)){
      //   found = true;
      // }
      return found;
    });
  }

}
