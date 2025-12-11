import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'mainAccountCodeFilterPipe'
})
export class MainAccountCodeFilterPipe implements PipeTransform {

  public transform(mainAccountCodes: any[], searchList: string[], subType: string): any[] {
    if (!mainAccountCodes || mainAccountCodes.length === 0) {
      return [];
    }
    if (subType && subType !== 'Memorandum') {
      mainAccountCodes = mainAccountCodes.filter(mac => mac.isFederal === true);
    }
    if (!searchList || searchList.length === 0) {
      return mainAccountCodes;
    }
    return mainAccountCodes.filter(mainAccountCode => {
      let found = true;
      if (searchList) {
        found = false;
        if (searchList.indexOf(mainAccountCode.code) > -1) {
          found = true;
        }
      }
      return (found);
    });
  }

}
