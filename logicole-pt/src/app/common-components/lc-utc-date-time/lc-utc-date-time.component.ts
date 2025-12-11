import { Component, OnInit, Input } from '@angular/core';

@Component({
  selector: 'lc-utc-date-time',
  templateUrl: './lc-utc-date-time.component.html',
})
export class LcUtcDateTimeComponent implements OnInit {

  @Input()
  public dateTimeValue: Date;

  constructor() { }

  public ngOnInit(): void {
  }

}
