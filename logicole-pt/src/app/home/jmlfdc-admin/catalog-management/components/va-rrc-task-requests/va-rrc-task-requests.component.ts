import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LoggerService, NotificationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {ItemTaskRequest} from '../../models/item-task-request.model'
import {ItemTaskRequestApiService} from '../../services/item-task-request-api.service';


@Component({
  selector: 'lc-va-rrc-task-requests',
  templateUrl: './va-rrc-task-requests.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class VaRrcTaskRequestsComponent implements OnInit, OnChanges, OnDestroy {
  @Output() public selectedTaskRequestIdToDisplay = new EventEmitter<string>();
  @Input() public currentlyActive: boolean;
  public searchResults: Array<ItemTaskRequest> = [];
  public selectedRow: ItemTaskRequest = null;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;


  @ViewChild('taskRequestsForm') public taskRequestsForm: NgForm;

  public viewDetailsHeaderButton: LcHeaderButton =       {
    text: 'View Details',
    actionId: 'viewDetails',
    icon: 'fa-compress-arrows-alt',
    tooltipSettings: {
      text: 'View Request Processing Details',
      placement: 'top',
      ariaLabel: 'view request processing details'
    },
    isDisabled: true,
  };

  public viewImportedRecordsButton: LcHeaderButton = {
    text: 'View Imported Records',
    actionId: 'viewImportedRecords',
    icon: 'fa-compress-arrows-alt',
    tooltipSettings: {
      text: 'View Imported Records',
      placement: 'top',
      ariaLabel: 'view imported records'
    },
    isDisabled: true
  };

  public deleteTaskRequestsButton: LcHeaderButton = {
    text: 'Delete Item Task Requests',
    actionId: 'deleteTaskRequest',
    icon: 'fa-compress-arrows-alt',
    tooltipSettings: {
      text: 'Delete Item Task Requests',
      placement: 'top',
      ariaLabel: 'Delete Item Task Requests'
    },
    isDisabled: true,
  };

  @ViewChild('taskRequestWrapper', { static: true })
  public taskRequestWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'taskRequestWrapper',
    title: 'Item Task Requests',
    dataFields: [
      {name: 'requestName', label: 'Request Name', filterable: true, sortable: true, exportable: true},
      {name: 'requestDate', label: 'Request Date', filterable: true, sortable: true, exportable: true},
      {name: 'requestType', label: 'Request Type', filterable: true, sortable: true, exportable: true},
      {name: 'status', label: 'Status', filterable: true, sortable: true, exportable: true},
      {name: 'pkiDn', label: 'Requester Distinguished Name', filterable: true, sortable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {label: 'Request Name', name: 'requestName'},
        {label: 'Request Date', name: 'requestDate'},
        {label: 'Request Type', name: 'requestType'},
        {label: 'Status', name: 'status'},
        {label: 'Requester Distinguished Name', name: 'pkiDn'},
      ],
      defaultSortField: 'itemId',
      sortDirection: '-'
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    headerButtons: [
      this.viewDetailsHeaderButton,
      this.viewImportedRecordsButton,
      this.deleteTaskRequestsButton
    ],
    exportSettings: {
      columns: [
        {
          header: 'Request Name',
          fieldName: 'requestName'
        },
        {
          header: 'Request Date',
          fieldName: 'requestDate'
        },
        {
          header: 'Request Type',
          fieldName: 'requestType'
        },
        {
          header: 'Status',
          fieldName: 'status'
        },
        {
          header: 'Requester Distinguished Name',
          fieldName: 'pkiDn'
        },
      ],
      fileName: 'taskRequests',
      generateHeaders: true,
      exportAsExcelCsv: true,
    },
    showRefresh: true
  };

  constructor(
    private logger: LoggerService,
    private itemTaskRequestApiService: ItemTaskRequestApiService,
    private notificationService: NotificationService,
  ) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public refreshButtonClicked(): void {
    this.onSearchClicked();
  }

  public onSearchClicked(): void {
    this.itemTaskRequestApiService.getAllItemTaskRequests()
      .pipe(takeUntil(this.destroy$))
      .subscribe(results => {
          if (results) {
            if (this.selectedRow) {
              this.selectedRow.selected = false;
            }
            this.searchResults = results as any;
            this.selectedRow = null;
          }
          this.populateDataWrapper();
        },
        error => {
          this.logger.error(JSON.stringify(error));
          this.notificationService.errorMsg('An error occurred while performing search.');
        }
      );

  }

  private populateDataWrapper() {
    this.taskRequestWrapperComponent.populateDataList(this.searchResults);
  }

  public selectRecord(record: ItemTaskRequest, radio: any): void {
    radio.checked = true;
    this.onCheckboxClicked(record);
  }

  public onCheckboxClicked(record: ItemTaskRequest): void {
    record.selected = true;
    if (this.selectedRow) {
      this.selectedRow.showDetails = false;
      this.viewDetailsHeaderButton.text = 'View Details';
    }
    this.selectedRow = record;
    this.viewImportedRecordsButton.isDisabled = true;
    if (this.selectedRow) {
      if (this.selectedRow.requestType === 'UploadCatalogData') {
        this.viewImportedRecordsButton.isDisabled = false;
      }
      this.deleteTaskRequestsButton.isDisabled = false;
      this.viewDetailsHeaderButton.isDisabled = false;
    }
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'viewDetails':
        this.selectedRow.showDetails = !this.selectedRow.showDetails;
        this.viewDetailsHeaderButton.text = this.selectedRow.showDetails ? 'Close Details'  : 'View Details';
        break;
      case 'process':
        this.processSelectedRecords();
        break;
      case 'viewImportedRecords':
        this.viewImportedRecordsClicked();
        break;
      case 'deleteTaskRequest':
        this.deleteTaskRequest();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public deleteTaskRequest() {
    this.itemTaskRequestApiService.deleteTaskRequest(this.selectedRow.id)
      .subscribe(result => {
        this.onSearchClicked();
          this.selectedTaskRequestIdToDisplay.emit(null);
          this.notificationService.successMsg('Request ' + this.selectedRow.id + ' successfully deleted.')
        },
        error => {
          this.logger.error(JSON.stringify(error));
          this.notificationService.errorMsg('An error occurred while performing delete.');
        })
  }

  public viewImportedRecordsClicked() {
    this.selectedTaskRequestIdToDisplay.emit(this.selectedRow.id);
  }

  public processSelectedRecords(): void {
  }

  public dataDisplayUpdated(data: ItemTaskRequest[]): void {
    this.searchResults = data.length ? data : [];
  }

  public trackByRecordId(index: number, record: ItemTaskRequest) {
    return record.id;
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['currentlyActive']) {
      const change = changes['currentlyActive'];
      if (change && this.currentlyActive === true) {
        this.onSearchClicked();
      }
    }
  }

}
