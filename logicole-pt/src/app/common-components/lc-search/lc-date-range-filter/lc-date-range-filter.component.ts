import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {SearchCriterion} from '../../../models/search-criterion.model';

@Component({
  selector: 'lc-date-range-filter',
  templateUrl: './lc-date-range-filter.component.html'
})
export class LcDateRangeFilterComponent implements OnInit {
  @Input() public filterId: string;
  @Input() public filterName: string = 'DateRange';
  @Input() public configuredFieldName: string = 'dateRange';
  @Input() public placeholder: string = 'Enter a date range';
  @Input() public placement: string = 'right';

  @Output() public statusChange = new EventEmitter<SearchCriterion>();
  public dateRange: Date[];

  constructor() {
  }

  public ngOnInit() {
    this.dateRange = null;
  }

  public emitChange() {
    this.statusChange.emit();
  }

  public buildFilter(): any {
    return {
      propName: this.configuredFieldName,
      propValues: this.dateRange,
      method: 'between'
    };
  }

  public onDateRangeChange(dateRange: Date[]): void {
    this.dateRange = dateRange;

    if (this.dateRange) {
      this.statusChange.emit(this.buildFilter());
    } else {
      this.statusChange.emit();
    }
  }

  public isFilterRequired(): boolean {
    return this.dateRange != null;
  }

  public reset(): void {
    this.dateRange = null;
  }
}
