import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'px'
})
export class PxPipe implements PipeTransform {

  public transform(value: any, args?: any): any {
    return value + 'px';
  }

}
