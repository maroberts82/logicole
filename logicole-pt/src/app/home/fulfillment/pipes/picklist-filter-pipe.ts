import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'picklistFilter',
  pure: false
})
export class PicklistFilterPipe implements PipeTransform {

  public transform(fulfillmentRecords: any[], searchText: string): any[] {
    if (!fulfillmentRecords || fulfillmentRecords.length === 0) {
      return [];
    }
    if (!searchText) {
      return fulfillmentRecords;
    }
    searchText = searchText.toLowerCase();
    return fulfillmentRecords.filter(fulfillmentRecord => {
      let found = false;
      if (fulfillmentRecord.picklistName.toLowerCase().includes(searchText)){
        found = true;
      }
      return found;
    });
  }
}

