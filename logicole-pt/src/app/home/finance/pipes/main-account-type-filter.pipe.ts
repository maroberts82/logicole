import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'mainAccountTypeFilterPipe'
})
export class MainAccountTypeFilterPipe implements PipeTransform {

  public transform(mainAccountTypes: any[], searchList: string[]): any[] {
    if (!mainAccountTypes || mainAccountTypes.length === 0) {
      return [];
    }
    if (!searchList || searchList.length === 0) {
      return mainAccountTypes;
    }
    return mainAccountTypes.filter(mainAccountType => {
      let found = true;
      if (searchList) {
        found = false;
        if (searchList.indexOf(mainAccountType.code) > -1) {
          found = true;
        }
      }
      return (found);
    });
  }

}
