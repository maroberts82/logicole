import { Pipe, PipeTransform } from '@angular/core';
import { FundUsageType } from '../models/fund-usage-type.model';

@Pipe({
  name: 'fundingNodeUsageIncludeFilterPipe'
})
export class FundingNodeUsageIncludeFilterPipe implements PipeTransform {

  public transform(usages: FundUsageType[], searchList: string[]): any[] {
    if (!usages || usages.length === 0) {
      return [];
    }
    if (!searchList || searchList.length === 0) {
      return [];
    }
    return usages.filter(usage => {
      let found = true;
      if (searchList) {
        found = false;
        if (searchList.indexOf(usage.name) >= 0) {
          found = true;
        }
      }
      return (found);
    });
  }

}
