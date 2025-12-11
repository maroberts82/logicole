import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'invOwnersFilterPipe',
  pure: false
})
export class InvOwnersFilterPipe implements PipeTransform {

  public transform(viewResults: any[], filterTest: string): any[] {
    if (!viewResults || viewResults.length === 0) {
      return [];
    }
    if (!filterTest) {
      return viewResults;
    }
    filterTest = filterTest.toLowerCase();
    return viewResults.filter(owner => {
      let found = false;
      if (owner.name.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (owner.description.toLowerCase().includes(filterTest)) {
        found = true;
      }
      return found;
    });
  }
}
