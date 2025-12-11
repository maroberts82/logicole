import {Component, Input, OnInit} from '@angular/core';

@Component({
  selector: 'lc-currency-cell',
  template: `<span>{{value | currency}}</span>`
})
export class LcCurrencyCellComponent implements OnInit {
  @Input()
  public value: string | number;
  public rowData: any;

  constructor() {
  }

  public ngOnInit() {
  }

}
