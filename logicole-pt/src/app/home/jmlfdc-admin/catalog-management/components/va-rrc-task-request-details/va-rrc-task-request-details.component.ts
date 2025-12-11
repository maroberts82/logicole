import {AfterContentChecked, Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild, Output, EventEmitter} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {AbiProduct} from '../../../../abi-search/models/abi-product';
import {ItemTaskRequest} from '../../models/item-task-request.model'
import {ItemTaskRequestApiService} from '../../services/item-task-request-api.service';
import {CatalogImportData} from '../../models/catalog-import-data.model';
import {ItemTaskRequestDetail} from '../../models/item-task-request-detail.model';


@Component({
  selector: 'lc-va-rrc-task-request-details',
  templateUrl: './va-rrc-task-request-details.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class VaRrcTaskRequestDetailsComponent implements OnInit, OnDestroy {
  @Input() public details: Array<ItemTaskRequestDetail>;

  public isLoading: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();


  @ViewChild('taskDetailsRequestWrapper', { static: true })
  public taskDetailsRequestWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'taskDetailsRequestWrapper',
    title: 'Item Task Details',
    sortSettings: {
      sortFields: [
        {label: 'Date', name: 'entryDate'},
        {label: 'Category', name: 'category'},
        {label: 'Level', name: 'detailLevel'},
        {label: 'Message', name: 'message'},
        {label: 'Exception', name: 'exceptionText'},
      ],
      defaultSortField: 'entryDate',
      sortDirection: '-'
    },
    dataFields: [
      {name: 'entryDate', label: 'Date', filterable: true, sortable: true, exportable: true},
      {name: 'category', label: 'Category', filterable: true, sortable: true, exportable: true},
      {name: 'detailLevel', label: 'Level', filterable: true, sortable: true, exportable: true},
      {name: 'message', label: 'Message', filterable: true, sortable: true, exportable: true},
      {name: 'exceptionText', label: 'Exception', filterable: true, sortable: true, exportable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: {
      columns: [
        {
          header: 'Date',
          fieldName: 'entryDate'
        },
        {
          header: 'Category',
          fieldName: 'category'
        },
        {
          header: 'Level',
          fieldName: 'detailLevel'
        },
        {
          header: 'Message',
          fieldName: 'message'
        },
        {
          header: 'Exception',
          fieldName: 'exceptionText'
        },
      ],
      fileName: 'taskRequestDetails',
      generateHeaders: true,
      exportAsExcelCsv: true,
    },
    showRefresh: true
  };

  constructor(
  ) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
