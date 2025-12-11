import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

@Pipe({
  name: 'pickRequestSearch',
  pure: false
})
export class PickRequestSearchPipe implements PipeTransform {

  constructor(private filterOn: FilterOnPipe){}

  public transform(pickRequests: any[], field: any, searchText: string): any[] {
    if (!pickRequests || pickRequests.length === 0) {
      return [];
    }
    if (!searchText) {
      return pickRequests;
    }
    searchText = searchText.toLowerCase();
    if (field == null || field === '') {
      return pickRequests.filter(pr => {
        let found = false;
        if (pr.itemDescription.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (pr.buyerRef.name.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (pr.enterpriseProductIdentifier.toLowerCase().includes(searchText)) {
          found = true;
        }
        return found;
      });
    } else {
      return this.filterOn.transform(pickRequests, field, searchText);
    }
  }
}

