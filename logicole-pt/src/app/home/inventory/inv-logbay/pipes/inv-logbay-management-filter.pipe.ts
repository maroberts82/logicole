import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'invLogbayManagementFilterPipe',
  pure: false
})
export class InvLogbayManagementFilterPipe implements PipeTransform {

  public transform(viewResults: any[], filterTest: string): any[] {
    if (!viewResults || viewResults.length === 0) {
      return [];
    }
    if (!filterTest) {
      return viewResults;
    }
    filterTest = filterTest.toLowerCase();
    return viewResults.filter(logBayItem => {
      let found = false;
      if (logBayItem.itemDescription.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (logBayItem.itemId.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (logBayItem.reportingService.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (logBayItem.reportingOrgRef.name.toLowerCase().includes(filterTest)) {
        found = true;
      }
      return found;
    });
  }
}
