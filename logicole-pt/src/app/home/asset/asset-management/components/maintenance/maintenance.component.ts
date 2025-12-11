import {Component, Injectable, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AssetService} from '../../services/asset.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {WorkOrderHistory} from '../../../../work-orders/models/work-order-history.model';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-maintenance',
  templateUrl: './maintenance.component.html',
  styleUrls: []
})

@Injectable()
export class MaintenanceComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loadingScheduledMaintRecords: boolean = false;
  public loadingUnScheduledMaintRecords: boolean = false;
  public canViewWorkOrders: boolean = false;

  @ViewChild('scheduledMaintWrapper', { static: true })
  public scheduledMaintWrapperComponent: LcDataWrapperComponent;
  public scheduledMaintWrapperSettings: LcDataWrapperSettings = {
    id: 'scheduledMaintWrapper',
    title: 'Scheduled Work Order History',
    showRefresh: false,
    isInnerObject: true,
    paginationSettings: {itemsPerPage: 25},
    dataFields: [
      {name: 'workOrderNumber', label: 'Work Order Number', sortable: true, filterable: true, exportable: true},
      {name: 'completionDate', label: 'Completion Date', sortable: true, filterable: true, exportable: true},
      {name: 'subject', label: 'Subject', sortable: true, filterable: true, exportable: true},
      {name: 'closeOutReason', label: 'Close Out Reason', sortable: true, filterable: true, exportable: true},
      {name: 'totalActualCosts', label: 'Costs', sortable: true, filterable: true, exportable: true},
      {name: 'currentStateName', label: 'Current State', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Work Order Number', fieldName: 'workOrderNumber'},
        {header: 'Completion Date', fieldName: 'completionDate'},
        {header: 'Subject', fieldName: 'subject'},
        {header: 'Close Out Reason', fieldName: 'closeOutReason'},
        {header: 'Costs', fieldName: 'totalActualCosts'},
        {header: 'Current State', fieldName: 'currentStateName'}
      ],
      generateHeaders: true,
      fileName: 'scheduledWorkOrderHistory',
      exportAsExcelCsv: false
    },
    isCollapsible: true,
  };

  @ViewChild('unscheduledMaintWrapper', { static: true })
  public unscheduledMaintWrapperComponent: LcDataWrapperComponent;
  public unscheduledMaintWrapperSettings: LcDataWrapperSettings = {
    id: 'unscheduledMaintWrapper',
    title: 'Unscheduled Work Order History',
    showRefresh: false,
    isInnerObject: true,
    paginationSettings: {itemsPerPage: 25},
    dataFields: [
      {name: 'workOrderNumber', label: 'Work Order Number', sortable: true, filterable: true, exportable: true},
      {name: 'completionDate', label: 'Completion Date', sortable: true, filterable: true, exportable: true},
      {name: 'subject', label: 'Subject', sortable: true, filterable: true, exportable: true},
      {name: 'closeOutReason', label: 'Close Out Reason', sortable: true, filterable: true, exportable: true},
      {name: 'totalActualCosts', label: 'Costs', sortable: true, filterable: true, exportable: true},
      {name: 'currentStateName', label: 'Current State', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Work Order Number', fieldName: 'workOrderNumber'},
        {header: 'Completion Date', fieldName: 'completionDate'},
        {header: 'Subject', fieldName: 'subject'},
        {header: 'Close Out Reason', fieldName: 'closeOutReason'},
        {header: 'Costs', fieldName: 'totalActualCosts'},
        {header: 'Current State', fieldName: 'currentStateName'}
      ],
      generateHeaders: true,
      fileName: 'unscheduledWorkOrderHistory',
      exportAsExcelCsv: false
    },
    isCollapsible: true
  };

  constructor(public assetService: AssetService,
              private utilService: UtilService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService) { }

  public ngOnInit() {
    this.loadWorkOrders();
    this.subscribeToRefresh();

   this.canViewWorkOrders = this.permissionService.checkElements(ElementConstants.WORK_ORDERS);
  }

 public scheduledMaintDataDisplayUpdated(data: WorkOrderHistory[]): void{
    this.assetService.scheduledMaintList = data;
 }

 public unscheduledMaintDataDisplayUpdated(data: WorkOrderHistory[]): void{
    this.assetService.unscheduledMaintList = data;
 }

 public getScheduledWorkOrders() {
   if (this.assetService.selectedAsset) {
     this.loadingScheduledMaintRecords = true;
     this.assetService.getWorkOrderHistoryByAssetId(this.assetService.selectedAsset.id, true, false)
       .pipe(takeUntil(this.destroy$))
       .subscribe(workOrders => {
         this.assetService.scheduledMaintList = workOrders;
         this.scheduledMaintWrapperComponent.populateDataList(this.assetService.scheduledMaintList);
         this.loadingScheduledMaintRecords = false;
       });
   }
 }

  public getUnscheduledWorkOrders() {
    if (this.assetService.selectedAsset) {
      this.loadingUnScheduledMaintRecords = true;
      this.assetService.getWorkOrderHistoryByAssetId(this.assetService.selectedAsset.id, false, true)
        .pipe(takeUntil(this.destroy$))
        .subscribe(workOrders => {
          this.assetService.unscheduledMaintList = workOrders;
          this.unscheduledMaintWrapperComponent.populateDataList(this.assetService.unscheduledMaintList);
          this.loadingUnScheduledMaintRecords = false;
        });
    }
  }

  private loadWorkOrders(): void{
    this.getScheduledWorkOrders();
    this.getUnscheduledWorkOrders();
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.assetService.refreshWorkOrders$,
      this.loadWorkOrders.bind(this));
  }

  public viewWorkOrderDetails(workOrderId: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {id: workOrderId}, true);
  }
}
