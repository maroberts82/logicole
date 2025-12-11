import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'sum'
})
export class SumPipe implements PipeTransform {
  public transform(items: any[], attr?: string): any {
    let sum = 0;
    if (attr) {
      return sum = items.reduce((a, b) => a + b[attr], 0);
    } else {
      return sum = items.reduce((a, b) => a + b, 0);
    }
    return sum;
  }
}
