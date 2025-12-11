import { Component, EventEmitter, Input, Output, OnInit } from '@angular/core';

@Component({
  selector: 'lc-search-filter-fields',
  templateUrl: './search-filter-fields.component.html'
})
export class SearchFilterFieldsComponent implements OnInit {
  @Input() public fiscalYears: any;
  @Input() public fiscalYear: string;
  @Input() public status: string;
  @Input() public type: string;
  @Output() public fiscalYearChange = new EventEmitter<string>();
  @Output() public statusChange = new EventEmitter<string>();
  @Output() public typeChange = new EventEmitter<string>();

  private _types: string[];
  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = '';

  constructor() { }

  get types(): string[] {
    return this._types;
  }

  @Input()
  set types(types: string[]) {
    // Always show 'All Types' at the top of the Type list
    const typeList = [];
    typeList.push('All Types');
    types.sort();
    for (const type of types) {
      typeList.push(type);
    }
    this._types = typeList;
  }

  public ngOnInit() {}

  public emitFiscalYearChange() {
    this.fiscalYearChange.emit(this.fiscalYear);
  }

  public emitStatusChange(filter: string) {
    this.status = filter;
    this.statusChange.emit(this.status);
  }

  public emitTypeChange() {
    this.typeChange.emit(this.type);
  }

}
