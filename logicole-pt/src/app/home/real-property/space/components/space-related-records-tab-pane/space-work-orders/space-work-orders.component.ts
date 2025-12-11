import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {ElementConstants, RouteConstants} from '../../../../../../constants';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

import {PermissionService} from '../../../../../../services/permission.service';
import {SpaceService} from '../../../../services/space.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';

import {WorkOrder} from '../../../../../work-orders/models/work-order.model';


@Component({
  selector: 'lc-space-work-orders',
  templateUrl: './space-work-orders.component.html',
  styles: []
})
export class SpaceWorkOrdersComponent implements OnInit, OnDestroy {
  public roomWorkOrders: WorkOrder[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public canViewSelectedWorkOrders: boolean = false;

  @ViewChild('workOrdersDataWrapper')
  public workOrdersDataWrapper: LcDataWrapperComponent;
  public workOrdersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workOrdersDataWrapper',
    title: 'Related Work Orders',
    isInnerObject: true,
    isCollapsible: true,
    dataFields: [
      {label: 'Work Order Number', name: 'workOrderNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Request Date', name: 'requestDate', sortable: true, filterable: true, exportable: true},
      {label: 'Requester', name: 'requesterName', sortable: true, filterable: true, exportable: true},
      {label: 'Priority', name: 'priorityGroupRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Subject', name: 'subject', sortable: true, filterable: true, exportable: true},
      {label: 'Classification', name: 'classificationTypeRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Status', name: 'status', sortable: true, filterable: true, exportable: true},
    ],
    exportSettings: {
      columns: [
        {header: 'Work Order Number', fieldName: 'workOrderNumber'},
        {header: 'Request Date', fieldName: 'requestDate'},
        {header: 'Requester', fieldName: 'requesterName'},
        {header: 'Priority', fieldName: 'priorityGroupRef.name'},
        {header: 'Subject', fieldName: 'subject'},
        {header: 'Classification', fieldName: 'classificationTypeRef.name'},
        {header: 'Status', fieldName: 'status'},
      ],
      generateHeaders: true,
      fileName: 'roomWorkOrders',
      exportAsExcelCsv: false,
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  @ViewChild('workOrdersTable', {static: true})
  public workOrdersTable: ElementRef<HTMLTableElement>;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  constructor(private navigationService: StateNavigationService,
              public spaceService: SpaceService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.canViewWorkOrderDetails();
    this.loadRoomWorkOrders();
    this.subscribeToWorkOrdersAfterUpdate();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public canViewWorkOrderDetails() {
    this.canViewSelectedWorkOrders = this.permissionService.checkElements(ElementConstants.WORK_ORDERS);
  }

  public subscribeToWorkOrdersAfterUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.spaceService.refreshWorkOrdersList$,
      this.populateWorkOrders.bind(this));
  }

  public loadRoomWorkOrders() {
    this.populateWorkOrders();
  }

  public populateWorkOrders(): void {
    this.roomWorkOrders = [];
    this.spaceService.getWorkOrdersByRoomId(this.spaceService.selectedRoom.id).pipe(takeUntil(this.destroy$)).subscribe(workOrders => {
      this.roomWorkOrders = [];
      for (let i = 0; workOrders != null && i < workOrders.length; i++) {
        this.roomWorkOrders.push(workOrders[i]);
      }

      if (this.workOrdersDataWrapper) {
        this.workOrdersDataWrapper.populateDataList(this.roomWorkOrders);
      }
    });
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.roomWorkOrders = allData || [];
  }

  public allDataUpdated(data: any[]): void {
  }

  public refreshButtonClicked(): void {
    this.populateWorkOrders();
  }

  public selectWorkOrder(selectedWorkOrder: WorkOrder): void {
    this.navigationService.navigateToStateWithDataParameters(
      RouteConstants.WORK_ORDER_DETAILS, {id: selectedWorkOrder.id}, true);
  }

}
