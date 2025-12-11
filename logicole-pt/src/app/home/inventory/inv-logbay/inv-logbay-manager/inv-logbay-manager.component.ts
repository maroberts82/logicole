import {Component, OnInit} from '@angular/core';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {LoggerService} from 'app/services/logger/logger.service';
import {RouteConstants} from '@lc-constants/*';
import {InvExcessService} from '../../services/inv-excess.service';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'lc-inv-logbay-manager',
  templateUrl: './inv-logbay-manager.component.html',
  styles: []
})
export class InvLogbayManagerComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public gettingLogbayItems: boolean = false;

  public collapsedAvailableItemsFlags: Array<boolean> = [];
  public collapsedShipmentStatusFlags: Array<boolean> = [];
  public collapsedDelinquentShipmentFlags: Array<boolean> = [];
  public collapsedLogbayHistoryFlags: Array<boolean> = [];

  public sortOrder: string = 'itemDescription';
  public fieldToSearch: any;
  public searchFields = [
    {field: '', label: 'Filter All Fields'},
    {field: 'itemDescription', label: 'Description'},
    {field: 'itemId', label: 'Item ID'},
  ];
  public searchText: string;

  public listStartIndex: number;
  public listEndIndex: number;
  public PAGE_SIZE: number = 10;

  public cardTitle: string;
  public cardTitleIcon: string = 'fa fa-cubes';
  public cardShowDownload: boolean = true;
  public cardShowGlobalSearch: boolean = false;
  public cardShowRefresh: boolean = true;
  public cardShowHeader: boolean = true;

  public viewAvailableItems: boolean = true;
  public viewShipmentStatuses: boolean = false;
  public viewDelinquentShipments: boolean = false;
  public viewLogbayHistoryEvents: boolean = false;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public invExcessService: InvExcessService) {
  }

  public ngOnInit() {
    this.sortOrder = 'itemDescription';
    this.fieldToSearch = this.searchFields[0].field;
    this.cardTitle = 'Available Items';
    this.listStartIndex = 0;
    this.listEndIndex = this.PAGE_SIZE;

    this.goToAvailableItems();
  }

  public goToAvailableItems() {
    this.viewAvailableItems = true;
    this.viewShipmentStatuses = false;
    this.viewDelinquentShipments = false;
    this.viewLogbayHistoryEvents = false;
    this.cardTitle = 'Available Items';
    this.gettingLogbayItems = true;
    this.invExcessService.getAvailableItems()
      .pipe(takeUntil(this.destroy$))
      .subscribe((_) => {
      this.gettingLogbayItems = false;
      this.setCollapsedAvailableItemsFlags();
    });
  }

  public goToShipmentStatuses() {
    this.viewAvailableItems = false;
    this.viewShipmentStatuses = true;
    this.viewDelinquentShipments = false;
    this.viewLogbayHistoryEvents = false;
    this.cardTitle = 'Shipment Status';
    this.gettingLogbayItems = true;
    this.invExcessService.getShipmentStatuses().then(result => {
      this.gettingLogbayItems = false;
      this.setCollapsedShipmentStatusFlags();
    });
  }

  public goToDelinquentShipments() {
    this.viewAvailableItems = false;
    this.viewShipmentStatuses = false;
    this.viewDelinquentShipments = true;
    this.viewLogbayHistoryEvents = false;
    this.cardTitle = 'Delinquent Shipments';
    this.gettingLogbayItems = true;
    this.invExcessService.getDelinquentShipments().then(result => {
      this.gettingLogbayItems = false;
      this.setCollapsedDelinquentShipmentFlags();
    });
  }

  public goToHistory() {
    this.viewAvailableItems = false;
    this.viewShipmentStatuses = false;
    this.viewDelinquentShipments = false;
    this.viewLogbayHistoryEvents = true;
    this.cardTitle = 'History';
    this.gettingLogbayItems = true;
    this.invExcessService.getLogbayHistoryEvents().then(result => {
      this.gettingLogbayItems = false;
      this.setCollapsedLogbayHistoryFlags();

    });
  }

  public goToLogbayItemDetails(row) {
    // this.logger.debug(`goToAvailableItemDetails row = ${JSON.stringify(row)}`);
    if (this.viewAvailableItems) {
      this.invExcessService.setSelectedEnterpriseExcessItem(row, '');
      this.navigationService.navigateTo(RouteConstants.INVENTORY_ENTERPRISE_EXCESS_AVAILABLE_ITEM_DETAILS_FROM_MANAGER);
    } else if (this.viewShipmentStatuses) {
      this.invExcessService.setSelectedEnterpriseExcessItem(row, 'Shipment Status');
      this.navigationService.navigateTo(RouteConstants.INVENTORY_ENTERPRISE_EXCESS_SHIPMENT_STATUS_DETAILS_FROM_MANAGER);
    } else if (this.viewDelinquentShipments) {
      this.invExcessService.setSelectedEnterpriseExcessItem(row, 'Delinquent Shipment');
      this.navigationService.navigateTo(RouteConstants.INVENTORY_ENTERPRISE_EXCESS_DELINQUENT_ITEM_DETAILS_FROM_MANAGER);
    } else if (this.viewLogbayHistoryEvents) {
      this.invExcessService.setSelectedEnterpriseExcessItem(row, 'History');
      this.navigationService.navigateTo(RouteConstants.INVENTORY_ENTERPRISE_EXCESS_ITEM_HISTORY_DETAILS_FROM_MANAGER);
    }
  }

  public setCollapsedAvailableItemsFlags() {
    this.collapsedAvailableItemsFlags = [];
    for (let i = 0; i < this.invExcessService.selectedEnterpriseExcessItems.length; i++) {
      this.collapsedAvailableItemsFlags.push(true);
    }
  }

  public setCollapsedShipmentStatusFlags() {
    this.collapsedShipmentStatusFlags = [];
    for (let i = 0; i < this.invExcessService.selectedEnterpriseExcessItems.length; i++) {
      this.collapsedShipmentStatusFlags.push(true);
    }
  }

  public setCollapsedDelinquentShipmentFlags() {
    this.collapsedDelinquentShipmentFlags = [];
    for (let i = 0; i < this.invExcessService.selectedEnterpriseExcessItems.length; i++) {
      this.collapsedDelinquentShipmentFlags.push(true);
    }
  }

  public setCollapsedLogbayHistoryFlags() {
    this.collapsedLogbayHistoryFlags = [];
    for (let i = 0; i < this.invExcessService.selectedEnterpriseExcessItems.length; i++) {
      this.collapsedLogbayHistoryFlags.push(true);
    }
  }

  public iconChange(i) {
    if (this.viewAvailableItems) {
      this.collapsedAvailableItemsFlags[i] = !this.collapsedAvailableItemsFlags[i];
    } else if (this.viewShipmentStatuses) {
      this.collapsedShipmentStatusFlags[i] = !this.collapsedShipmentStatusFlags[i];
    } else if (this.viewDelinquentShipments) {
      this.collapsedDelinquentShipmentFlags[i] = !this.collapsedDelinquentShipmentFlags[i];
    } else if (this.viewLogbayHistoryEvents) {
      this.collapsedLogbayHistoryFlags[i] = !this.collapsedLogbayHistoryFlags[i];
    }
  }

  public exportClick() {
    if (this.viewAvailableItems) {
      //
    } else if (this.viewShipmentStatuses) {
      //
    } else if (this.viewDelinquentShipments) {
      //
    } else if (this.viewLogbayHistoryEvents) {
      //
    }
  }

  public refreshClick() {
    if (this.viewAvailableItems) {
      this.goToAvailableItems();
    } else if (this.viewShipmentStatuses) {
      this.goToShipmentStatuses();
    } else if (this.viewDelinquentShipments) {
      this.goToDelinquentShipments();
    } else if (this.viewLogbayHistoryEvents) {
      this.goToHistory();
    }
  }

  public onSearch(value: string): void {

  }
}
