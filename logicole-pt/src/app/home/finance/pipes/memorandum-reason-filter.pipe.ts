import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'memorandumReasonFilterPipe'
})
export class MemorandumReasonFilterPipe implements PipeTransform {

  public transform(memorandumReasons: any[], searchList: string[]): any[] {
    if (!memorandumReasons || memorandumReasons.length === 0) {
      return [];
    }
    if (!searchList || searchList.length === 0) {
      return memorandumReasons;
    }
    return memorandumReasons.filter(memorandumReason => {
      let found = true;
      if (searchList) {
        found = false;
        if (searchList.indexOf(memorandumReason.name) > -1) {
          found = true;
        }
      }
      return (found);
    });
  }

}
