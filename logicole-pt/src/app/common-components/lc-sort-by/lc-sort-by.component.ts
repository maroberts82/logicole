import { Component, EventEmitter, Input, Output, OnInit } from '@angular/core';

@Component({
  selector: 'lc-sort-by',
  templateUrl: './lc-sort-by.component.html'
})
export class LcSortByComponent implements OnInit {
  @Input() public inputId: string;
  @Input() public title: string;
  @Input() public lcSortByFields: any;
  @Input() public sortField: string;
  @Input() public sortDirection: string;
  @Output() public sortOrder = new EventEmitter<string>();

  public btnClicked: boolean = false;

  constructor() { }

  public ngOnInit() {
  }

  public emitChange() {
    this.sortOrder.emit(this.sortDirection + this.sortField);
  }

  public toggleSortDirection() {
    this.btnClicked = true;
    if (this.sortDirection === '-') {
      this.sortDirection = '';
    } else {
      this.sortDirection = '-';
    }
    this.emitChange();
  }

}
