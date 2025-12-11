import { Pipe, PipeTransform } from '@angular/core';
import {DatePipe} from '@angular/common';
import {ContentConstants} from '../constants';

@Pipe({
  name: 'dmlesDateTime'
})
export class DmlesDateTimePipe  extends DatePipe implements PipeTransform {

  public transform(value: any, args?: any): any {
    if (args) {
      return super.transform(value, ContentConstants.FORMAT_DATE_TIME, args);
    } else {
      return super.transform(value, ContentConstants.FORMAT_DATE_TIME);
    }
  }

}
