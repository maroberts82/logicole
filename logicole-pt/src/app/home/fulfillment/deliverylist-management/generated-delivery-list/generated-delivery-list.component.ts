import {Component, EventEmitter, OnInit, Output, ViewChild} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {DeliveryList} from '../../models/delivery-list.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {InventorySystem} from '../../../inventory/models/inv-system.model';
import {RouteConstants} from '@lc-constants/*';
import {DeliveryListItem} from '../../models/delivery-list-item.model';
import {LoggerService} from '@lc-logger-service';
import {LocationService} from '../../../inventory/services/location.service';
import {DeliverylistManagementService} from '../services/deliverylist-management.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {DmlesTrueFalsePipe} from '../../../../pipes/dmles-true-false.pipe';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-generated-delivery-list',
  templateUrl: './generated-delivery-list.component.html',
  styles: [
  ]
})
export class GeneratedDeliveryListComponent implements OnInit {
  @Output() public hasData = new EventEmitter<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  private forceDataWrapperCollapseablesToCloseSubject$ = new Subject<boolean>();
  private forceDataWrapperCollapseablesToClose$: Observable<boolean> = this.forceDataWrapperCollapseablesToCloseSubject$.asObservable();

  private componentName: string = 'Confirm Deliverylist Component';
  public deliverylists: Array<DeliveryList> = [];
  public displayDeliveryLists: Array<DeliveryList> = [];
  public confirmingList: boolean = false;
  public loadingLists: boolean = false;
  public searchingForOwners: boolean = false;
  public stagedItemCount: number;
  public userList: string[] = ['User 1'];
  public listExpandFlags: boolean[] = [];
  // map for 'expanded/collapsed' state of every delivery list
  public delivListToDisplayCollapseState: Map<string, boolean> = new Map();

  public dataInDisplayChanged(deliveryLists: Array<DeliveryList>) {
    this.displayDeliveryLists = deliveryLists;
    this.forceDataWrapperCollapseablesToCloseSubject$.next(true);
  }

  @ViewChild('deliverylistManagementComponentWrapper', {static: true})
  public deliverylistManagementWrapperComponent: LcDataWrapperComponent;
  public deliverylistManagementWrapperSettings: LcDataWrapperSettings = {
    id: 'deliverylistManagementComponentWrapper',
    title: 'Delivery Lists',
    titleIcon: 'fas fa-clipboard-list',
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
      defaultSortField: 'buyerRef.name'
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  public deliverylistManagementPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  constructor(private logger: LoggerService,
              public locationService: LocationService,
              private deliverylistService: DeliverylistManagementService,
              public notificationService: NotificationService,
              public dmlesTrueFalsePipe: DmlesTrueFalsePipe,
              private utilService: UtilService,
              private navigationService: StateNavigationService) { }

  public ngOnInit() {
    this.loadInventoryOwners();
    this.subscribeToDeliveryListAfterUpdate();

    // This forces collapseables to closed state any time the wrapper's table content is changed
    this.forceDataWrapperCollapseablesToClose$
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(updated => {
        this.refreshDisplayExpandStates();
    });
  }

  public getDeliveryLists(){
    this.loadingLists = true;
    this.deliverylistService.getDeliverylistRecords(this.locationService.selectedInventorySystemId).then(result => {
      this.deliverylists = result;
      this.configureWrapperFilterSortFields(this.deliverylists);
      this.loadingLists = false;
      this.deliverylistManagementWrapperComponent.populateDataList(this.deliverylists);
    });
  }

  public loadInventoryOwners(){
    this.searchingForOwners = true;
    this.locationService.getInventorySystems()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result: Array<InventorySystem>) => {
          if (result.length > 0){
            this.getDeliveryLists();
          }
          this.searchingForOwners = false;
        },
        error => {
          this.searchingForOwners = false;
        });
  }

  public processDeliveryList(recordOut){
    this.deliverylistService.processDeliveryList(recordOut).then(result => {
      if (result) {
        this.notificationService.successMsg('The Delivery List has been processed.');
        this.getDeliveryLists();
        this.deliverylistService.refreshPrintDeliveryList$.next(true);
      }
    });
  }

  public trackActiveData(index: number, data: DeliveryListItem) {
    return data.id;
  }

  public isGroupExpanded(x: number): boolean {
    return this.listExpandFlags[x];
  }

  private refreshDisplayExpandStates() {
    // remove any map entries which are no longer in the display entries
    this.delivListToDisplayCollapseState.forEach((value, key) => {
      if (!this.displayDeliveryLists.some(elem => elem.id === key)) {
        this.delivListToDisplayCollapseState.delete(key);
      }
    })
    // add any display entries to the map which are not yet in the map
    this.displayDeliveryLists.forEach(elem => {
      if (!this.delivListToDisplayCollapseState.has(elem.id)) {
          this.delivListToDisplayCollapseState.set(elem.id, false);
      };
    })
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

  updateCollapseState(listId: string) {
    const currState: boolean = this.delivListToDisplayCollapseState.get(listId);
    this.delivListToDisplayCollapseState.set(listId, !currState);
  }

  public subscribeToDeliveryListAfterUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.deliverylistService.refreshDeliveryList$,
      this.getDeliveryLists.bind(this));
  }
}
