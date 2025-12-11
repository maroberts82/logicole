import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'invExcessRequestFilterPipe',
  pure: false
})
export class InvExcessRequestFilterPipe implements PipeTransform {

  public transform(viewResults: any[], filterTest: string): any[] {
    if (!viewResults || viewResults.length === 0) {
      return [];
    }
    if (!filterTest) {
      return viewResults;
    }
    filterTest = filterTest.toLowerCase();
    return viewResults.filter(excessRequest => {
      let found = false;
      if (excessRequest.description.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (excessRequest.itemId.toLowerCase().includes(filterTest)) {
        found = true;
      }
      return found;
    });
  }
}
