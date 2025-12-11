import {Component, Input, OnChanges, SimpleChanges} from '@angular/core';
import {DataField} from '@lc-common-components';

@Component({
  selector: 'lc-data-wrapper-table',
  templateUrl: './lc-data-wrapper-table.component.html'
})
export class LcDataWrapperTableComponent implements OnChanges {

  @Input()
  public tableId: string;
  @Input()
  public dataFields: DataField[];
  @Input()
  public dataList: any[];
  @Input()
  public recordIdentifier: string;
  @Input()
  public isMultiSelectEnabled: boolean;

  public isAllSelected: boolean;

  constructor() {
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes && changes.hasOwnProperty('isMultiSelectEnabled')) {
      this.isAllSelected = false;
    }
  }

  public trackByRecordIdentifier(index: number, record: any): string | number {
    if (this.recordIdentifier && record.hasOwnProperty(this.recordIdentifier)) {
      return record[this.recordIdentifier];
    } else {
      return index;
    }
  }

  public onSelectAllSwitchClick(): void {
    this.dataList.forEach(record => record['selected'] = this.isAllSelected);
  }

  public executeCallback(event: MouseEvent, callback: Function, record: any): void {
    event.preventDefault();
    callback(record);
  }
}
