import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'subAllocationHolderFilterPipe'
})
export class SubAllocationHolderFilterPipe implements PipeTransform {

  public transform(subAllocationHolders: any[], searchList: string[]): any[] {
    if (!subAllocationHolders || subAllocationHolders.length === 0) {
      return [];
    }
    if (!searchList || searchList.length === 0) {
      return subAllocationHolders;
    }
    return subAllocationHolders.filter(subAllocationHolder => {
      let found = true;
      if (searchList) {
        found = false;
        if (searchList.indexOf(subAllocationHolder.code) > -1) {
          found = true;
        }
      }
      return (found);
    });
  }

}
