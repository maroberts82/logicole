import {Component, Input, OnInit} from '@angular/core';

@Component({
  selector: 'lc-utc-date',
  templateUrl: './lc-utc-date.component.html'
})
export class LcUtcDateComponent implements OnInit {

  @Input()
  public dateValue: Date;

  constructor() { }

  public ngOnInit(): void {
  }

}
