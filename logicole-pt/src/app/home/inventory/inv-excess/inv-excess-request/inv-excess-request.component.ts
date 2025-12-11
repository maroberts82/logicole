import {Component, OnInit} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvExcessService} from '../../services/inv-excess.service';
import {RouteConstants} from '@lc-constants/*';
import {InventoryService} from '../../services/inventory.service';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';
import * as $ from 'jquery';
import {LoginService, NotificationService} from '@lc-services/*';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'lc-inv-excess-request',
  templateUrl: './inv-excess-request.component.html',
  styles: []
})
export class InvExcessRequestComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public gettingRequestsForMyOrganizationsExcessItems: boolean = false;
  public collapsedExcessRequestFlags: Array<boolean> = [];

  public gettingMyOrganizationsRequestsForExcessItems: boolean = false;
  public collapsedMyOrgsRequestsFlags: Array<boolean> = [];

  public gettingMyCustomersRequestsForExcessItems: boolean = false;
  public collapsedMyCustomersRequestsFlags: Array<boolean> = [];

  public viewRequestsForMyOrganizationsExcessItems: boolean = true;
  public viewMyOrganizationsRequestsForExcessItems: boolean = false;
  public viewMyCustomersRequestsForExcessItems: boolean = false;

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

  public cardTitle: string = 'Requests for My Organization\'s Excess Items';
  public cardTitleMyOrgsRequests: string = 'My Organization\'s Requests';
  public cardTitleMyCustomersRequests: string = 'My Customers\'s Requests';
  public cardTitleIcon: string = 'fa fa-paper-plane';
  public cardShowDownload: boolean = true;
  public cardShowGlobalSearch: boolean = false;
  public cardShowRefresh: boolean = true;
  public cardShowHeader: boolean = true;

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              public invExcessService: InvExcessService,
              public inventoryService: InventoryService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private filterOn: FilterOnPipe) {
  }

  public ngOnInit() {
    this.logger.debug(`this.loginService.getCurrentUserProfileNodeRefId() = ${JSON.stringify(this.loginService.getCurrentUserProfileNodeRefId())}`);

    this.sortOrder = 'itemDescription';
    this.fieldToSearch = this.searchFields[0].field;
    this.listStartIndex = 0;
    this.listEndIndex = this.PAGE_SIZE;

    this.getData();
  }

  public getData(): void {
    this.getRequestsForMyOrganizationsExcessItems();
    this.getMyOrganizationsRequestsForExcessItems();
    this.getMyCustomersRequestsForExcessItems();
  }

  private getRequestsForMyOrganizationsExcessItems() {
    this.gettingRequestsForMyOrganizationsExcessItems = true;
    this.invExcessService.getMyExcessReportsWithActiveRequests()
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
      this.gettingRequestsForMyOrganizationsExcessItems = false;

      this.listStartIndex = 0;
      this.listEndIndex = this.PAGE_SIZE;
      this.setCollapsedFlags();

    }, error => {
      this.logger.error(`getRequestsForMyOrganizationsExcessItems() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Requests For My Organizations Excess Items');
      this.gettingRequestsForMyOrganizationsExcessItems = false;
    });
  }

  private getMyOrganizationsRequestsForExcessItems() {
    this.gettingMyOrganizationsRequestsForExcessItems = true;
    this.invExcessService.getExcessRequestsByOrgId(this.loginService.getCurrentUserProfileNodeRefId())
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
      this.gettingMyOrganizationsRequestsForExcessItems = false;

      this.listStartIndex = 0;
      this.listEndIndex = this.PAGE_SIZE;
      this.setCollapsedMyOrgsRequestsFlags();

    }, error => {
      this.logger.error(`getMyOrganizationsRequestsForExcessItems() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching My Organizations Requests For Excess Items');
      this.gettingMyOrganizationsRequestsForExcessItems = false;
    });
  }

  private getMyCustomersRequestsForExcessItems() {
    this.gettingMyCustomersRequestsForExcessItems = true;
    this.invExcessService.getActiveExcessRequestsFromCustomers()
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
      this.gettingMyCustomersRequestsForExcessItems = false;

      this.listStartIndex = 0;
      this.listEndIndex = this.PAGE_SIZE;
      this.setCollapsedMyCustomersRequestsFlags();

    }, error => {
      this.logger.error(`getMyCustomersRequestsForExcessItems() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching My Customers Requests For Excess Items');
      this.gettingMyCustomersRequestsForExcessItems = false;
    });
  }

  public goToRequestsForMyOrganizationsExcessItems() {
    this.viewRequestsForMyOrganizationsExcessItems = true;
    this.viewMyOrganizationsRequestsForExcessItems = false;
    this.viewMyCustomersRequestsForExcessItems = false;
    this.getRequestsForMyOrganizationsExcessItems();
  }

  public goToMyOrganizationsRequestsForExcessItems() {
    this.viewRequestsForMyOrganizationsExcessItems = false;
    this.viewMyOrganizationsRequestsForExcessItems = true;
    this.viewMyCustomersRequestsForExcessItems = false;
    this.getMyOrganizationsRequestsForExcessItems();
  }

  public goToMyCustomersRequestsForExcessItems() {
    this.viewRequestsForMyOrganizationsExcessItems = false;
    this.viewMyOrganizationsRequestsForExcessItems = false;
    this.viewMyCustomersRequestsForExcessItems = true;
    this.getMyCustomersRequestsForExcessItems();
  }

  public iconChange(i) {
    this.collapsedExcessRequestFlags[i] = !this.collapsedExcessRequestFlags[i];
  }

  // This is for the expanding and collapsing icons
  public setCollapsedFlags() {
    this.collapsedExcessRequestFlags = [];
    for (let i = 0; i < this.invExcessService.requestsForMyOrgsExcessItems.length; i++) {
      this.collapsedExcessRequestFlags.push(true);
    }
  }

  private collapseExcessRequest() {
    for (let i = 0; i < this.collapsedExcessRequestFlags.length; i++) {
      $('#collapseExcessRequest' + i).removeClass('show');
    }
  }

  public iconMyOrgsRequestsChange(i) {
    this.collapsedMyOrgsRequestsFlags[i] = !this.collapsedMyOrgsRequestsFlags[i];
  }

  // This is for the expanding and collapsing icons
  public setCollapsedMyOrgsRequestsFlags() {
    this.collapsedMyOrgsRequestsFlags = [];
    for (let i = 0; i < this.invExcessService.myOrgsRequestsForExcessItems.length; i++) {
      this.collapsedMyOrgsRequestsFlags.push(true);
    }
  }

  private collapseMyOrgsRequests() {
    for (let i = 0; i < this.collapsedMyOrgsRequestsFlags.length; i++) {
      $('#collapseMyOrgsRequests' + i).removeClass('show');
    }
  }

  public iconMyCustomersRequestsChange(i) {
    this.collapsedMyCustomersRequestsFlags[i] = !this.collapsedMyCustomersRequestsFlags[i];
  }

  // This is for the expanding and collapsing icons
  public setCollapsedMyCustomersRequestsFlags() {
    this.collapsedMyCustomersRequestsFlags = [];
    for (let i = 0; i < this.invExcessService.myCustomersRequestsForExcessItems.length; i++) {
      this.collapsedMyCustomersRequestsFlags.push(true);
    }
  }

  private collapseMyCustomersRequests() {
    for (let i = 0; i < this.collapsedMyCustomersRequestsFlags.length; i++) {
      $('#collapseMyCustomersRequests' + i).removeClass('show');
    }
  }

  public exportClick() {
    this.logger.debug(`exportClick`);
  }

  public refreshClick() {
    this.logger.debug(`refreshClick`);
  }

  public onSearch(searchValue: string) {
    this.logger.debug(`onSearch() searchValue = ${searchValue}`);
  }

  public lcOnRefresh(refresh: string) {
    this.logger.debug(`refreshClick > ${refresh}`);
  }

  public goToExcessDetails(row) {
    this.logger.debug(`row = ${JSON.stringify(row)}`);
    this.invExcessService.setSelectedExcessRequestItem(row);
    this.inventoryService.getInventoryRecordById(row.inventoryRecordId).then(result => {
      this.invExcessService.setInventoryRecordOfSelectedExcessItem(result);
      this.navigationService.navigateTo(RouteConstants.INVENTORY_SITE_EXCESS_MANAGEMENT_DETAILS);
    }, error => {
      this.logger.error(`getInventoryRecordById() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Inventory Record');
    });
  }

  public goToExcessStatusDetails(row) {
    this.logger.debug(`row = ${JSON.stringify(row)}`);
    this.invExcessService.setSelectedExcessRequestItem(row);
    this.inventoryService.getInventoryRecordById(row.inventoryRecordId).then(result => {
      this.invExcessService.setInventoryRecordOfSelectedExcessItem(result);
      this.navigationService.navigateTo(RouteConstants.INVENTORY_SITE_EXCESS_MANAGEMENT_STATUS);
    }, error => {
      this.logger.error(`getInventoryRecordById() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Inventory Record');
    });
  }

  public goToCustomerExcessDetails(row) {
    this.logger.debug(`row = ${JSON.stringify(row)}`);
    this.invExcessService.setSelectedExcessRequestItem(row);
    this.inventoryService.getInventoryRecordById(row.inventoryRecordId).then(result => {
      this.invExcessService.setInventoryRecordOfSelectedExcessItem(result);
      this.navigationService.navigateTo(RouteConstants.INVENTORY_CUSTOMER_EXCESS_MANAGEMENT_DETAILS);
    }, error => {
      this.logger.error(`getInventoryRecordById() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Inventory Record');
    });
  }
}
