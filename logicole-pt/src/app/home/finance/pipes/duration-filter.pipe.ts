import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'durationFilterPipe'
})
export class DurationFilterPipe implements PipeTransform {

  public transform(durations: any[], limitList: number[], filterList: number[]): any[] {
    if (!durations || durations.length === 0) {
      return [];
    }

    const hasLimit: boolean = limitList && limitList.length > 0;
    const hasFilter: boolean = filterList && filterList.length > 0;

    if (!hasLimit && !hasFilter) {
      return durations;
    }
    return durations.filter(duration => {
      let limitFound = true;
      let filterFound = true;
      if (hasLimit) {
        limitFound = false;
        if (limitList.indexOf(duration) > -1) {
          limitFound = true;
        }
      }
      if (hasFilter) {
        filterFound = false;
        if (filterList.indexOf(duration) > -1) {
          filterFound = true;
        }
      }
      return (limitFound && filterFound);
    });
  }

}
