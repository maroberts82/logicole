import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'dodaacFilterPipe'
})
export class DodaacFilterPipe implements PipeTransform {

  public transform(dodaacs: any[], searchValue: string): any[] {
    if (!dodaacs || dodaacs.length === 0) {
      return [];
    }
    if (!searchValue || searchValue.length === 0) {
      return dodaacs;
    }
    return dodaacs.filter(dodaac => {
      if (searchValue) {
        if (dodaac.dodaacId.toLowerCase().indexOf(searchValue.toLowerCase()) > -1 ||
          dodaac.dodaacName.toLowerCase().indexOf(searchValue.toLowerCase()) > -1) {
          return true;
        }
      }
      return false;
    });
  }
}
