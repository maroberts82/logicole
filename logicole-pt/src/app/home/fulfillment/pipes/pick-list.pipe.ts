import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

@Pipe({
  name: 'pickListSearch',
  pure: false
})
export class PickListSearchPipe implements PipeTransform {

  constructor(private filterOn: FilterOnPipe){}

  public transform(pickLists: any[], field: any, searchText: string): any[] {
    if (!pickLists || pickLists.length === 0) {
      return [];
    }
    if (!searchText) {
      return pickLists;
    }
    searchText = searchText.toLowerCase();
    if (field == null || field === '') {
      return pickLists.filter(pl => {
        let found = false;
        if (pl.name.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (pl.number.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (pl.assignedUser.toLowerCase().includes(searchText)) {
          found = true;
        }
        return found;
      });
    } else {
      return this.filterOn.transform(pickLists, field, searchText);
    }
  }
}

