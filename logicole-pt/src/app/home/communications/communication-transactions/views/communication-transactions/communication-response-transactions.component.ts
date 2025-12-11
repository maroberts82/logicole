import {Component, OnInit, ViewChild} from '@angular/core';
import {DateRange} from '../../../../../models/date-range.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {DatePipe} from '@angular/common';
import {CommunicationsAdminApiService} from '../../../services/communications-admin-api.service';
import {ResponseDisplayRecord} from '../../../models/response-display-record.model';
import {CommunicationsAdminService} from '../../../services/communications-admin.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-communication-response-transactions',
  templateUrl: './communication-response-transactions.component.html'
})
export class CommunicationResponseTransactionsComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public responseDisplayRecords: Array<ResponseDisplayRecord>;
  public selectedRequestType: string;
  public selectedRequestSubtype: string;
  public responseViewElement: string = ElementConstants.COMMUNICATIONS_RESPONSE_VIEW;

  public requestTypeOptions: Array<string> = [];
  public requestSubtypeOptions: Array<string> = [];
  public isLoadingRequestTypeOptions: boolean;
  public isLoadingRequestSubtypeOptions: boolean;

  public requestTypeSelections: object[] = [];
  public requestSubtypeSelections: object[] = [];

  @ViewChild('transactionsWrapperComponent', {static: true})
  public transactionsWrapperComponent: LcDataWrapperComponent;
  public transactionsWrapperSettings: LcDataWrapperSettings = {
    id: 'transactionsWrapper',
    title: 'Communication Response Transactions Data',
    titleIcon: 'fas fa-server',
    dataFields: [
      { name: 'processDate', label: 'Process Date', sortable: true, filterable: false, exportable: true},
      { name: 'type', label: 'Type', sortable: true, filterable: true, exportable: true},
      { name: 'subtype', label: 'Sub-Type', sortable: true, filterable: true, exportable: true},
      { name: 'owningNodeName', label: 'Organization', sortable: true, filterable: true, exportable: true},
      { name: 'owningNodeIdentifier', label: 'Organization Id', sortable: true, filterable: true, exportable: true},
      { name: 'contractNumber', label: 'Contract Number', sortable: true, filterable: true, exportable: true},
      { name: 'callNumber', label: 'Call Number', sortable: true, filterable: true, exportable: true},
      { name: 'sourceOfSupplyCode', label: 'Source', sortable: true, filterable: true, exportable: true},
      { name: 'transformationStatus', label: 'Transform Status', sortable: true, filterable: true, exportable: true},
      { name: 'transmissionStatus', label: 'Transmission Status', sortable: true, filterable: true, exportable: true},
      { name: 'transmitFilename', label: 'File Name', sortable: true, filterable: true, exportable: true},
      { name: 'userId', label: 'Submitter', sortable: true, filterable: true, exportable: true},
      { name: 'responseUuid', label: 'Identifier', sortable: true, filterable: true, exportable: true},
      { name: 'direction', label: 'Direction', sortable: true, filterable: true, exportable: true},
      { name: 'dismissibleErrorIndicator', label: 'Dismissible', sortable: true, filterable: true, exportable: true},
      { name: 'dismissErrorIndicator', label: 'Dismissed', sortable: true, filterable: true, exportable: true},
      { name: 'beforeImage', label: 'Before Image', sortable: true, filterable: true, exportable: true},
      { name: 'afterImage', label: 'After Image', sortable: true, filterable: true, exportable: true},
      ],
    sortSettings: {
      sortFields: [
        { name: 'processDate', label: 'Process Date'},
        { name: 'type', label: 'Type'},
        { name: 'subtype', label: 'Sub-Type'},
        { name: 'owningNodeName', label: 'Organization'},
        { name: 'owningNodeIdentifier', label: 'Organization Id'},
        { name: 'contractNumber', label: 'Contract Number'},
        { name: 'callNumber', label: 'Call Number'},
        { name: 'sourceOfSupplyCode', label: 'Source'},
        { name: 'transformationStatus', label: 'Transform Status'},
        { name: 'transmissionStatus', label: 'Transmission Status'},
        { name: 'transmitFilename', label: 'File Name'},
        { name: 'userId', label: 'Submitter'},
        { name: 'direction', label: 'Direction'},
        { name: 'dismissibleErrorIndicator', label: 'Dismissible'},
        { name: 'dismissErrorIndicator', label: 'Dismissed'},
      ],
      sortDirection: '-',
      defaultSortField: 'processDate'
    },
    exportSettings: {
      columns: [
        {fieldName: 'processDate', header: 'Process Date'},
        {fieldName: 'type', header: 'Type'},
        {fieldName: 'subtype', header: 'Subtype'},
        {fieldName: 'owningNodeName', header: 'Organization'},
        {fieldName: 'owningNodeIdentifier', header: 'Organization Id'},
        {fieldName: 'contractNumber', header: 'Contract Number'},
        {fieldName: 'callNumber', header: 'Call Number'},
        {fieldName: 'sourceOfSupplyCode', header: 'Source'},
        {fieldName: 'beforeImage', header: 'Before Image'},
        {fieldName: 'afterImage', header: 'After Image'},
        {fieldName: 'httpResponse', header: 'Http Response'},
        {fieldName: 'httpResponseHeaders', header: 'Http Response Headers'},
        {fieldName: 'transformationStatus', header: 'Transformation Status'},
        {fieldName: 'transformationStatusDetails', header: 'Transformation Status Details'},
        {fieldName: 'transmissionStatus', header: 'Transmission Status'},
        {fieldName: 'transmissionStatusDetails', header: 'Transmission Status Details'},
        {fieldName: 'transmitFileName', header: 'Filename'},
        {fieldName: 'userId', header: 'Submitter'},
        {fieldName: 'responseUuid', header: 'Identifier'},
        {fieldName: 'direction', header: 'Direction'},
        {fieldName: 'dismissibleErrorIndicator', header: 'Dismissible'},
        {fieldName: 'dismissErrorIndicator', header: 'Dismissed'},
      ],
      generateHeaders: true,
      fileName: 'communicationResponseTransactionData',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 100
    },
    showRefresh: true
  };


  public bsRangeValue: Date[];
  public dateRange: DateRange = new DateRange();

  constructor(private logger: LoggerService,
              private datePipe: DatePipe,
              private communicationsAdminApiService: CommunicationsAdminApiService,
              private communicationsAdminService: CommunicationsAdminService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.dateRange.endDate = new Date();
    this.dateRange.startDate = new Date();
    this.dateRange.startDate.setDate(this.dateRange.startDate.getDate() - 1);
    this.bsRangeValue = [this.dateRange.startDate, this.dateRange.endDate];
    this.requestTypes();
    this.requestSubtypes();
  }

  public getCommunicationsResponseDisplayRecords() {
    this.communicationsAdminApiService.getResponseDisplayRecords(
      this.dateRange.startDate, this.dateRange.endDate,
      this.selectedRequestType, this.selectedRequestSubtype).subscribe((result) => {
      this.responseDisplayRecords = result;
      this.dataUpdated();
    });
  }

  private dataUpdated() {
    this.transactionsWrapperComponent.populateDataList(this.responseDisplayRecords);
    this.transactionsWrapperComponent.isLoading = false;
  }

  public dataDisplayUpdated(data) {
    this.responseDisplayRecords = data.length ? data : [];
  }

  public onDateRangeChange(event) {
    if (event && event.length > 1) {
      this.bsRangeValue[0] = event[0];
      this.bsRangeValue[1] = event[1];
      this.setStartDate(this.bsRangeValue[0]);
      this.setEndDate(this.bsRangeValue[1]);
    }
  }

  public setStartDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.dateRange.startDate = new Date(this.datePipe.transform(newValue, ContentConstants.FORMAT_DATE_TIME));
    } else {
      this.dateRange.startDate = null;
    }
  }

  public setEndDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.dateRange.endDate = new Date(this.datePipe.transform(newValue, ContentConstants.FORMAT_DATE_TIME));
    } else {
      this.dateRange.endDate = null;
    }
  }

  public trackActiveData(index: number, data: ResponseDisplayRecord) {
    return data.id;
  }

  public goToDetails(data: ResponseDisplayRecord) {
    this.communicationsAdminService.currentResponseDisplayRecordMap = this.transactionsWrapperComponent.orderedDataMap;
    this.communicationsAdminService.currentResponseDisplayRecord = data;
    this.stateNavigationService.navigateTo(RouteConstants.COMMUNICATION_TRANSACTION_DETAILS);
  }

  private isDateValid(dateValue?: Date) {
    const date = dateValue;
    if (date && date.toString() !== 'Invalid Date') {
      return true;
    } else {
      return false;
    }
  }

  private requestTypes(): void {
    this.isLoadingRequestTypeOptions = true;
    this.communicationsAdminService.getRequestTypes().pipe(
      tap(() => this.isLoadingRequestTypeOptions = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.requestTypeOptions = results;
      this.requestTypeSelections.push({value: '', text: 'All'});
      for (let i = 0; i < this.requestTypeOptions.length; i++) {
        this.requestTypeSelections.push({value: this.requestTypeOptions[i], text: this.requestTypeOptions[i]});
      }
    });
  }

  private requestSubtypes(): void {
    this.isLoadingRequestSubtypeOptions = true;
    this.communicationsAdminService.getRequestSubtypes().pipe(
      tap(() => this.isLoadingRequestSubtypeOptions = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.requestSubtypeOptions = results;
      this.requestSubtypeSelections.push({value: '', text: 'All'});
      for (let i = 0; i < this.requestSubtypeOptions.length; i++) {
        this.requestSubtypeSelections.push({value: this.requestSubtypeOptions[i], text: this.requestSubtypeOptions[i]});
      }
    });
  }


}
