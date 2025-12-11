import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {SectionService} from '../../../../services/section.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {WorkOrder} from '../../../../../work-orders/models/work-order.model';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-section-work-orders',
  templateUrl: './section-work-orders.component.html',
  styles: []
})

export class SectionWorkOrdersComponent implements OnInit, OnDestroy {
  public sectionWorkOrders: WorkOrder[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public canViewSelectedWorkOrders: boolean = false;
  public isLoadingWorkOrders: boolean = false;

  @ViewChild('workOrdersDataWrapper')
  public workOrdersDataWrapper: LcDataWrapperComponent;
  public workOrdersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workOrdersDataWrapper',
    title: 'Related Work Orders',
    isInnerObject: false,
    dataFields: [
      {label: 'Work Order Number', name: 'workOrderNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Request Date', name: 'requestDate', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {label: 'Requester', name: 'requesterName', sortable: true, filterable: true, exportable: true},
      {label: 'Priority', name: 'priorityGroupRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Subject', name: 'subject', sortable: true, filterable: true, exportable: true},
      {label: 'Classification', name: 'classificationTypeRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Status', name: 'workflowState.currentStep.name', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: "Filter Work Orders",
      ariaLabel: "Filter Work Orders"
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'sectionWorkOrders',
      exportAsExcelCsv: false
    },
    isCollapsible: true,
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
              private permissionService: PermissionService,
              public sectionService: SectionService,
              public utilService: UtilService){
  }

  public ngOnInit() {
    this.canViewWorkOrderDetails();
    this.loadSectionWorkOrders();
    this.subscribeToWorkOrdersAfterUpdate();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public canViewWorkOrderDetails(){
    this.canViewSelectedWorkOrders = this.permissionService.checkElements(ElementConstants.WORK_ORDERS);
  }
  public subscribeToWorkOrdersAfterUpdate() {
  this.utilService.subscribeToRefresh(this.destroy$,
    this.sectionService.refreshWorkOrdersList$,
    this.populateWorkOrders.bind(this));
  }

  public loadSectionWorkOrders() {
    this.populateWorkOrders();
  }

  public populateWorkOrders(): void {
    this.sectionWorkOrders = [];
    this.isLoadingWorkOrders = true;
    this.sectionService.getWorkOrdersBySectionId(this.sectionService.selectedSection.id)
       .pipe(takeUntil(this.destroy$))
       .subscribe( workOrders => {

         for ( let i: number = 0; workOrders != null && i < workOrders.length; i++ ) {
           const filtered = this.sectionWorkOrders.filter(obj => {
             return obj.id === workOrders[i].id;
           });
           if (filtered.length === 0) {
             this.sectionWorkOrders.push(workOrders[i]);
           }
         }

         if ( this.workOrdersDataWrapper ) {
           this.workOrdersDataWrapper.populateDataList(this.sectionWorkOrders);
         }
         this.isLoadingWorkOrders = false;
       });
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.sectionWorkOrders = allData || [];
  }

  public allDataUpdated(data: any[]): void {
  }

  public refreshButtonClicked(): void {
    this.populateWorkOrders();
  }

  public selectWorkOrder(selectedWorkOrder: WorkOrder): void {
    if (selectedWorkOrder != null) {
       this.navigationService.navigateToStateWithDataParameters(
         RouteConstants.WORK_ORDER_DETAILS,
         {'id': selectedWorkOrder.id}, true);
    }
  }
}
