import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'fundCodeFilterPipe'
})
export class FundCodeFilterPipe implements PipeTransform {

  public transform(fundCodes: any[], searchList: string[]): any[] {
    if (!fundCodes || fundCodes.length === 0) {
      return [];
    }
    if (!searchList || searchList.length === 0) {
      return fundCodes;
    }
    return fundCodes.filter(fundCode => {
      let found = true;
      if (searchList) {
        found = false;
        if (searchList.indexOf(fundCode.code) > -1) {
          found = true;
        }
      }
      return (found);
    });
  }

}
