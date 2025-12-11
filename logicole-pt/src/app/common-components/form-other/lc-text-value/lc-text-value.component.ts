import { Component, OnInit, Input } from '@angular/core';

@Component({
  selector: 'lc-text-value',
  templateUrl: './lc-text-value.component.html'
})
export class LcTextValueComponent implements OnInit {

  @Input() public label: string;
  @Input() public value: string;

  constructor() { }

  public ngOnInit() {
  }

}
