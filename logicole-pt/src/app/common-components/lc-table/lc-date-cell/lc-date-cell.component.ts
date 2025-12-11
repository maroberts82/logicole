import {Component, Input, OnInit} from '@angular/core';
import {ContentConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-date-cell',
  template: `<span>{{ value | date:dateFormat }}</span>`
})
export class LcDateCellComponent implements OnInit {
  @Input()
  public value: string | number;
  public dateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;

  constructor() { }

  public ngOnInit() {
  }

}
