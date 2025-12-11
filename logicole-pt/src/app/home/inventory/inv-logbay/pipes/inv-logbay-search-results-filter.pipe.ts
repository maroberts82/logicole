import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'invLogbaySearchResultsFilterPipe',
  pure: false
})
export class InvLogbaySearchResultsFilterPipe implements PipeTransform {

  public transform(viewResults: any[], filterTest: string): any[] {
    if (!viewResults || viewResults.length === 0) {
      return [];
    }
    if (!filterTest) {
      return viewResults;
    }
    filterTest = filterTest.toLowerCase();
    return viewResults.filter(availableItem => {
      let found = false;
      if (availableItem.itemDescription.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (availableItem.itemId.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (availableItem.reportingService.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (availableItem.reportingOrgRef.name.toLowerCase().includes(filterTest)) {
        found = true;
      }
      return found;
    });
  }
}
