import {ChangeDetectorRef, Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, PrintService} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {InventorySystem} from '../../../inventory/models/inv-system.model';
import {DeliveryListItem} from '../../models/delivery-list-item.model';
import {DeliveryList} from '../../models/delivery-list.model';
import {Observable, Subject} from 'rxjs';
import {DeliverylistManagementService} from '../services/deliverylist-management.service';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {PermissionService} from '../../../../services/permission.service';
import {UtilService} from '../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {DeliverylistManagementApiService} from '../services/deliverylist-management-api.service';
import {LocationService} from '../../../inventory/services/location.service';
import {DmlesTrueFalsePipe} from '../../../../pipes/dmles-true-false.pipe';

@Component({
  selector: 'lc-print-delivery-list',
  templateUrl: './print-delivery-list.component.html'
})
export class PrintDeliveryListComponent implements OnInit {
  @Input() public deliveryListId: string = '';
  @Output() public refreshRequired = new EventEmitter<string>();
  @Output() public hasData = new EventEmitter<boolean>();

  @ViewChild('printDeliveryListComponentWrapper', {static: true})
  public printDeliveryListWrapperComponent: LcDataWrapperComponent;
  public printDeliveryListWrapperSettings: LcDataWrapperSettings = {
    id: 'printDeliveryListComponentWrapper',
    title: 'Print Delivery Lists',
    titleIcon: 'fas fa-print',
    dataFields: [
      {name: 'name', label: 'Name', filterable: true, sortable: true, dataType: 'string'},
      {name: 'hazardousYesNoString', label: 'Hazardous Item', filterable: true, sortable: true, dataType: 'string'},
      {name: 'controlledYesNoString', label: 'Controlled Item', filterable: true, sortable: true, dataType: 'string'},
      {name: 'locationNameForViewFilterSort', label: 'Delivery Location', filterable: true, dataType: 'string'},
    ],
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'hazardousYesNoString', label: 'Hazardous Item'},
        {name: 'controlledYesNoString', label: 'Controlled Item'},
        {name: 'locationNameForViewFilterSort', label: 'Delivery Location'}
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    headerButtons: [{
      text: 'Print Preview Selected Items',
      actionId: 'previewSelected',
      icon: 'fa-print',
      tooltipSettings: {
        text: 'Click in order to see a print preview of the Delivery Lists which are selected below',
        placement: 'right',
        ariaLabel: 'Click in order to see a print preview of the Delivery Lists which are selected below'
      },
      isDisabled: false,
    }, {
      text: 'Print Selected Items',
      actionId: 'printSelected',
      icon: 'fa-print',
      tooltipSettings: {
        text: 'Click in order to print the Delivery Lists which are selected below',
        placement: 'right',
        ariaLabel: 'Click in order to print the Delivery Lists which are selected below'
      },
      isDisabled: false,

    }],
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  public printDeliveryListPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  public noDataMessage = 'No Delivery Lists Found';
  public loadingInventorySystem = false;
  public loadingDeliveryLists = false;
  public listExpandFlags: boolean[] = [];
  public isAllChecked: boolean = false;
  public loadingLists: boolean = false;
  public viewProcessedDeliveryLists: boolean = false;
  public deliveryLists: DeliveryList[] = [];
  public pDisplayDeliveryLists: Array<DeliveryList> = [];
  public selected: boolean = false;
  public searchingForOwners: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public gettingData = true;
  public deliveryList: DeliveryList;
  public shipAddress: string;

  private pForceDataWrapperCollapseablesToCloseSubject$ = new Subject<boolean>();
  private pForceDataWrapperCollapseablesToClose$: Observable<boolean> = this.pForceDataWrapperCollapseablesToCloseSubject$.asObservable();
  // map for 'expanded/collapsed' state of every delivery list
  public pDelivListToDisplayCollapseState: Map<string, boolean> = new Map();

  constructor(public printService: PrintService,
              public deliverylistManagementService: DeliverylistManagementService,
              public locationService: LocationService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private changeDetectorRef: ChangeDetectorRef,
              private deliverylistManagementApi: DeliverylistManagementApiService,
              public dmlesTrueFalsePipe: DmlesTrueFalsePipe,
              private notificationService: NotificationService) { }

  public ngOnInit() {
    this.loadInventoryOwners();
    this.subscribeToPrintDeliveryListAfterUpdate();

    // This forces collapseables to closed state any time the wrapper's table content is changed
    this.pForceDataWrapperCollapseablesToClose$
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(updated => {
      this.refreshDisplayExpandStates();
    });

  }

  public isGroupExpanded(x: number): boolean {
    return this.listExpandFlags[x];
  }

  public printDeliveryListDataDisplayUpdated(data: any): void {
    this.deliveryLists = data.length ? data : [];
  }

  public trackActiveData(index: number, data: DeliveryListItem) {
    return data.id;
  }

  public getProcessedDeliveryLists(){
    this.loadingLists = true;
    this.deliverylistManagementService.getProcessedDeliverylistRecords(this.locationService.selectedInventorySystemId).then(result => {
      this.deliveryLists = result;
      this.configureWrapperFilterSortFields(this.deliveryLists);
      this.loadingLists = false;
      this.printDeliveryListWrapperComponent.populateDataList(this.deliveryLists);
    });
  }

  public goToPrintDeliveryList(deliveryListId: string, printDirectly: boolean): void {
    this.deliverylistManagementService.deliveryListId = deliveryListId;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.FULFILLMENT_DELIVERY_LIST_REPORT,
      {component: 'DeliveryListReportComponent', goPrint: printDirectly, fulfillmentManagementActiveTab: 'printDeliveryListComponent' });
  }

  public goToProcessedDeliveryLists(){
    this.viewProcessedDeliveryLists = true;
    this.getProcessedDeliveryLists();
  }

  public printMultipleDeliveryLists(printDirectly: boolean) {
    const printListIds = this.pDisplayDeliveryLists.filter(f => f.selected).map(m => m.id);;
    if (!printListIds || printListIds.length === 0) {
      this.notificationService.errorMsg('Please select at least one Delivery List to print.');
      return;
    }
    this.deliverylistManagementService.deliveryListIds = printListIds;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.FULFILLMENT_DELIVERY_LIST_REPORT,
      {component: 'DeliveryListMultipleReportsComponent', goPrint: printDirectly, fulfillmentManagementActiveTab: 'printDeliveryListComponent'});
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'previewSelected':
        this.printMultipleDeliveryLists(false);
        break;
      case 'printSelected':
        this.printMultipleDeliveryLists(true);
        break;
    }
  }

  public deliverySelectionChanged(deliveryList: DeliveryList) {
    let foundNonSelected = false;

    if (!deliveryList.selected) {
      this.isAllChecked =  false;
    }  else {
      this.deliveryLists.forEach(rec => {
        if (!rec.selected) {
          foundNonSelected = true;
        }
      });
      if (!foundNonSelected) {this.isAllChecked = true; }
    }
  }

  public toggleAll() {
    this.pDisplayDeliveryLists.forEach(pDisplayDeliveryListsElem => {
      this.deliveryLists.forEach(deliveryListsElem => {
        if (pDisplayDeliveryListsElem.id === deliveryListsElem.id) {
          if (this.isAllChecked) {
            deliveryListsElem.selected = true;
            pDisplayDeliveryListsElem.selected = true;
          } else {
            deliveryListsElem.selected = false;
            pDisplayDeliveryListsElem.selected = false;
          }
        }
      })
    });
  }
  public loadInventoryOwners(){
    this.searchingForOwners = true;
    this.locationService.getInventorySystems()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result: Array<InventorySystem>) => {
          if (result.length > 0){
            this.getProcessedDeliveryLists();
          }
          this.searchingForOwners = false;
        },
        error => {
          this.searchingForOwners = false;
        });
  }

  private configureWrapperFilterSortFields(deliveryLists: Array<DeliveryList>) : void {
    if (!(deliveryLists && deliveryLists.length)) {
      return;
    }
    // iterate through the deliverylists, from its first deliveryListItem entry, copy attribute values
    // to the parent deliveryList
    deliveryLists.forEach(dlist => {
      dlist.controlledYesNoString = this.dmlesTrueFalsePipe.transform(dlist.isControlledItem);
      dlist.hazardousYesNoString = this.dmlesTrueFalsePipe.transform(dlist.isHazardous);
      dlist.locationNameForViewFilterSort = ''; // TO DO ONCE location origination is determined
    })
  }

  public dataInDisplayChanged(deliveryLists: Array<DeliveryList>) {
    this.pDisplayDeliveryLists = deliveryLists;
    this.pForceDataWrapperCollapseablesToCloseSubject$.next(true);
  }

  private refreshDisplayExpandStates() {
    // remove any map entries which are no longer in the display entries
    this.pDelivListToDisplayCollapseState.forEach((value, key) => {
      if (!this.pDisplayDeliveryLists.some(elem => elem.id === key)) {
        this.pDelivListToDisplayCollapseState.delete(key);
      }
    })
    // add any display entries to the map which are not yet in the map
    this.pDisplayDeliveryLists.forEach(elem => {
      if (!this.pDelivListToDisplayCollapseState.has(elem.id)) {
        this.pDelivListToDisplayCollapseState.set(elem.id, false);
      };
    })
  }

  updateCollapseState(listId: string) {
    const currState: boolean = this.pDelivListToDisplayCollapseState.get(listId);
    this.pDelivListToDisplayCollapseState.set(listId, !currState);
  }

  public subscribeToPrintDeliveryListAfterUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.deliverylistManagementService.refreshPrintDeliveryList$,
      this.getProcessedDeliveryLists.bind(this));
  }
}
