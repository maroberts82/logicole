import {Component, OnInit, ViewChild} from '@angular/core';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepApiService} from '../services/slep-api.service';
import {NsnManagementStateService} from './services/nsn-management-state.service';
import {SlepNsn} from '../models/slep-nsn';
import {PermissionService} from '../../../services/permission.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {UtilService} from '../../../services/util.service';
import {DatePipe} from '@angular/common';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NsnManagementApiService} from './services/nsn-management-api.service';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';

@Component({
  selector: 'app-nsn-management',
  templateUrl: './nsn-management.component.html'
})
export class NsnManagementComponent implements OnInit {

  public hasEditPermission: boolean = false;
  public displayData: Array<SlepNsn> = [];
  public loadingData: boolean = false;

  @ViewChild('nsnManagementWrapperComponent', {static: true})
  public nsnManagementWrapperComponent: LcDataWrapperComponent;
  public nsnManagementWrapperSettings: LcDataWrapperSettings = {
    id: 'nsnManagementWrapperComponent',
    title: 'NSN Management',
    titleIcon: 'fas fa-list-ol',
    dataFields: [
      {label: 'NSN', name: 'nsn', sortable: true, filterable: true, exportable: true},
      {label: 'Nomenclature', name: 'nomenclature', sortable: true, filterable: true, exportable: true},
      {label: 'NSN Status', name: 'nsnStatus', sortable: true, filterable: true, exportable: true},
      {label: 'Unit of Issue Code', name: 'unitOfIssueCode', sortable: true, filterable: true, exportable: true},
      {label: 'Unit of Issue Quantity', name: 'unitOfIssueQty', sortable: true, filterable: true, exportable: true},
      {label: 'Unit Price', name: 'unitPrice', sortable: true, filterable: true, exportable: true},
      {label: 'Comments', name: 'comment', sortable: true, filterable: true, exportable: true},
      {label: 'Updated Date', name: 'updatedDate', sortable: true, filterable: true, exportable: true},
    ],
    sortSettings: {
      sortDirection: '-',
      defaultSortField: 'nomenclature'
    },
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'NSN',
          fieldName: 'nsn'
        },
        {
          header: 'Nomenclature',
          fieldName: 'nomenclature'
        },
        {
          header: 'NSN Status',
          fieldName: 'nsnStatus'
        },
        {
          header: 'Unit of Issue Code',
          fieldName: 'unitOfIssueCode'
        },
        {
          header: 'Unit of Issue Quantity',
          fieldName: 'unitOfIssueQty'
        },
        {
          header: 'Unit Price',
          fieldName: 'unitPrice',
          dataType: 'money'
        },
        {
          header: 'Comments',
          fieldName: 'comment'
        },
        {
          header: 'Updated Date',
          fieldName: 'updatedDate'
        }
      ],
      generateHeaders: true,
      fileName: 'nsnManagementResults',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 50
    },
    showRefresh: true
  };

  public nsnManagementPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  private addNewNsnHeaderButton: LcHeaderButton = {
    actionId: 'goToAddNsnButton',
    text: 'Add New NSN',
    icon: 'fa-plus',
    tooltipSettings: {
      text: 'Click to add a new NSN',
      placement: 'right',
      ariaLabel: 'Create a record for a new SLEP National Stock Number.'
    }
  };

  constructor(private loggerService: LoggerService,
              private notificationService: NotificationService,
              public nsnManagementStateService: NsnManagementStateService,
              private permissionService: PermissionService,
              private slepApiService: SlepApiService,
              private nsnManagementApiService: NsnManagementApiService,
              public utilService: UtilService,
              private datePipe: DmlesDatePipe,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.hasEditPermission = this.permissionService.checkElements(ElementConstants.SLEP_NSN_MANAGE);
    if (this.hasEditPermission) {
      this.addHeaderButton(this.addNewNsnHeaderButton);
    }
    this.getNsnList();
    this.subscribeToRefresh();
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.nsnManagementWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  public goToAddNsn(): void {
    this.stateNavigationService.navigateToState(RouteConstants.SLEP_ADD_NSN);
  }

  public goToEditNsn(selectedSlepNsn: SlepNsn): void {
    this.nsnManagementStateService.editSlepNsn = selectedSlepNsn;
    this.stateNavigationService.navigateToState(RouteConstants.SLEP_EDIT_NSN);
  }

  public populateDataList() {
    if (this.nsnManagementWrapperComponent) {
      this.nsnManagementWrapperComponent.populateDataList(this.displayData);
    }
  }

  public getNsnList() {
    const datePipe = new DatePipe('en-US');

    this.nsnManagementStateService.getNsnList()
      .pipe(finalize(() => {
        this.loadingData = false;
      }),
      takeUntil(this.destroy$))
      .subscribe(result => {
        this.displayData = result;
        for (let i: number = 0; i < this.displayData.length; i++) {
           if (!this.utilService.isNullOrEmpty(this.displayData[i].updatedDate)) {
             this.displayData[i].updatedDate = this.datePipe.transform(this.displayData[i].updatedDate);
            }
        }
        this.populateDataList();
      });
  }

  public nsnManagementDataDisplayUpdated(data: any): void {
    this.displayData = data.length ? data : [];
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.nsnManagementApiService.displayData$,
      this.getNsnList.bind(this));
  }
}
