import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'invPotentialExcessFilterPipe',
  pure: false
})
export class InvPotentialExcessFilterPipe implements PipeTransform {

  public transform(viewResults: any[], filterTest: string): any[] {
    if (!viewResults || viewResults.length === 0) {
      return [];
    }
    if (!filterTest) {
      return viewResults;
    }
    filterTest = filterTest.toLowerCase();
    return viewResults.filter(potentialExcess => {
      let found = false;
      if (potentialExcess.itemDescription.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (potentialExcess.itemId.toLowerCase().includes(filterTest)) {
        found = true;
      }
      return found;
    });
  }
}
