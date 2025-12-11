import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'fiscalYearFilterPipe'
})
export class FiscalYearFilterPipe implements PipeTransform {

  public transform(fiscalYears: any[], searchList: string[]): any[] {
    if (!fiscalYears || fiscalYears.length === 0) {
      return [];
    }
    if (!searchList || searchList.length === 0) {
      return fiscalYears;
    }
    return fiscalYears.filter(fiscalYear => {
      let found = true;
      if (searchList) {
        found = false;
        if (searchList.indexOf(fiscalYear) > -1) {
          found = true;
        }
      }
      return (found);
    });
  }

}
