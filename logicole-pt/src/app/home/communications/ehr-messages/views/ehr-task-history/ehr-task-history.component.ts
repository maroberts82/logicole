import {Component, OnInit, ViewChild} from '@angular/core';
import {EhrTaskHistoryRecord} from '../../models/ehr-task-history-record.model';
import {LoggerService} from '@lc-logger-service';
import {DatePipe} from '@angular/common';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {UtilService} from '../../../../../services/util.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ContentConstants, ElementConstants} from '../../../../../constants/index';
import {DateRange} from '../../../../../models/date-range.model';

@Component({
  selector: 'lc-ehr-task-history',
  templateUrl: './ehr-task-history.component.html'
})
export class EhrTaskHistoryComponent implements OnInit {

  public selectedCategory: string;
  public selectedStartIndex: number;
  public selectedMaxRowsToReturn: number;
  public taskHistoryCategories: Array<string> = [];
  public isLoadingCategories: boolean = false;
  public bsRangeValue: Date[];
  public dateRange: DateRange = new DateRange();
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  @ViewChild('taskHistoryWrapper', { static: true })
  public taskHistoryWrapperComponent: LcDataWrapperComponent;
  public taskHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'taskHistoryWrapper',
    title: 'EHR Task History',
    titleIcon: 'fas fa-bars',
    filterSettings: {
      fields: [
        'entryDateFormatted',
        'category',
        'logLevel',
        'message',
        'userPkiDn',
        'exceptionText',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'entryDateFormatted', label: 'Entry Date'},
        {name: 'category', label: 'Category'},
        {name: 'logLevel', label: 'Log Level'},
        {name: 'message', label: 'Message'},
        {name: 'userPkiDn', label: 'User'},
        {name: 'exceptionText', label: 'Exception'},
      ],
      sortDirection: '-',
      defaultSortField: 'entryDateFormatted'
    },
    exportSettings: {
      columns: [
        {fieldName: 'entryDateFormatted', header: 'Entry Date'},
        {fieldName: 'category', header: 'Category'},
        {fieldName: 'logLevel', header: 'Log Level'},
        {fieldName: 'message', header: 'Message'},
        {fieldName: 'userPkiDn', header: 'User'},
        {fieldName: 'exceptionText', header: 'Exception'},
      ],
      generateHeaders: true,
      fileName: 'taskHistoryData',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: true
  };

  constructor(private logger: LoggerService, private datePipe: DatePipe,
              private utilService: UtilService,
              public communicationsEhrService: CommunicationsEhrService) { }

  public ngOnInit() {
    this.loadTaskHistoryCategories();
    this.communicationsEhrService.taskHistoryWrapperComponent = this.taskHistoryWrapperComponent;
    this.dateRange.endDate = new Date();
    this.dateRange.startDate = new Date();
    this.dateRange.startDate.setDate(this.dateRange.startDate.getDate() - 1);
    this.bsRangeValue = [this.dateRange.startDate, this.dateRange.endDate];
  }

  private loadTaskHistoryCategories(): void {
    this.isLoadingCategories = true;
    this.communicationsEhrService.getTaskHistoryCategories().subscribe((categories) => {
      this.taskHistoryCategories = categories;
      this.isLoadingCategories = false;
    });
  }

  public searchTaskHistory(): void {
    this.communicationsEhrService.searchTaskHistory(this.dateRange, this.selectedCategory, this.selectedStartIndex, this.selectedMaxRowsToReturn);
  }

  public setStartDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.dateRange.startDate = newValue;
    } else {
      this.dateRange.startDate = null;
    }
  }

  public setEndDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.dateRange.endDate = newValue;
    } else {
      this.dateRange.endDate = null;
    }
  }

  private isDateValid(dateValue?: Date) {
    const date = dateValue;
    if (date && date.toString() !== 'Invalid Date') {
      return true;
    } else {
      return false;
    }
  }

  public categoryChanged(): void { }

  public taskHistoryDisplayUpdated(data: any): void {
    this.communicationsEhrService.taskHistorySearchResults = data.length ? data : [];
  }

  public trackActiveData(index: number, data: EhrTaskHistoryRecord) {
    return data.id;
  }

  public compareCategoryById(c1: any, c2: any) {
    return c1 && c2 ? c1.id === c2.id : c1 === c2;
  }

  public activeDataSelected(data: EhrTaskHistoryRecord): void { }

  public onDateRangeChange(event) {
    if (event && event.length > 1) {
      this.bsRangeValue[0] = event[0];
      this.bsRangeValue[1] = event[1];
      this.setStartDate(this.bsRangeValue[0]);
      this.setEndDate(this.bsRangeValue[1]);
    } else {
      this.dateRange.startDate = null;
      this.dateRange.endDate = null;
    }
  }
}
