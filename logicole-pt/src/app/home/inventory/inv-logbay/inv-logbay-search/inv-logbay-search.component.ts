import {Component, OnInit} from '@angular/core';
import {SidePanelService} from '../../../../services/side-panel.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {LoggerService} from 'app/services/logger/logger.service';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';
import * as $ from 'jquery';
import {RouteConstants} from '@lc-constants/*';
import {InvExcessService} from '../../services/inv-excess.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-logbay-search',
  templateUrl: './inv-logbay-search.component.html',
  styles: []
})
export class InvLogbaySearchComponent implements OnInit {
  private componentName: string = 'Inventory Logbay Search Component';

  public searchInput: string = '';
  public searchButtonClicked: boolean = false;

  public gettingAvailableItems: boolean = false;

  public sortOrder: string = 'itemDescription';
  public fieldToSearch: any;
  public searchFields = [
    {field: '', label: 'Filter All Fields'},
    {field: 'itemDescription', label: 'Description'},
    {field: 'itemId', label: 'Item ID'},
    {field: 'reportingService', label: 'Reported Service'},
    {field: 'reportingOrgRef.name', label: 'Reported Organization'}];
  public searchText: string;

  public collapsedAvailableItemsFlags: Array<boolean> = [];

  public listStartIndex: number;
  public listEndIndex: number;
  public PAGE_SIZE: number = 10;

  constructor(private logger: LoggerService,
              public sidePanelService: SidePanelService,
              private navigationService: StateNavigationService,
              public invExcessService: InvExcessService,
              private notificationService: NotificationService,
              private filterOn: FilterOnPipe) {

    this.logger.info(`${this.componentName} - Start`);

    // see if the searchInput string has been saved and, if so, restore it
    this.searchInput = this.invExcessService.getSavedSearchInput();
    if (this.searchInput.length > 0) {
      this.searchButtonClicked = true;
      this.getAvailableItems();
    }
  }

  public ngOnInit() {
    this.sortOrder = 'itemDescription';
    this.fieldToSearch = this.searchFields[0].field;
    this.listStartIndex = 0;
    this.listEndIndex = this.PAGE_SIZE;
  }

  public clearSearchInput() {
    this.searchInput = '';
    this.invExcessService.setSavedSearchInput(this.searchInput);
    this.searchButtonClicked = false;
  }

  public iconChange(i) {
    this.collapsedAvailableItemsFlags[i] = !this.collapsedAvailableItemsFlags[i];
  }

  // This is for the expanding and collapsing icons
  public setCollapsedFlags() {
    this.collapsedAvailableItemsFlags = [];
    for (let i = 0; i < this.invExcessService.getCurrentLogbaySearchResults().length; i++) {
      this.collapsedAvailableItemsFlags.push(true);
    }
  }

  private collapseAvailableItems() {
    for (let i = 0; i < this.collapsedAvailableItemsFlags.length; i++) {
      $('#collapseviewAvailableItemss' + i).removeClass('show');
    }
  }

  private getAvailableItems() {
    this.gettingAvailableItems = true;
    this.invExcessService.doLogbaySearch().then(result => {
      // this.logger.debug(`getAvailableItems() - result = ${result}`);
      this.gettingAvailableItems = false;

      this.listStartIndex = 0;
      this.listEndIndex = this.PAGE_SIZE;
      this.setCollapsedFlags();

    }, error => {
      this.logger.error(`getAvailableItems() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Available Items');
      this.gettingAvailableItems = false;
    });
  }


  public onSubmit() {
    this.invExcessService.setSavedSearchInput(this.searchInput);
    this.searchButtonClicked = true;
    this.getAvailableItems();
  }

  public goToAvailableItemDetails(row) {
    this.logger.debug(`goToAvailableItemDetails row = ${JSON.stringify(row)}`);
    this.invExcessService.setSelectedEnterpriseExcessItem(row, 'Available');
    this.navigationService.navigateTo(RouteConstants.INVENTORY_ENTERPRISE_EXCESS_AVAILABLE_ITEM_DETAILS_FROM_SEARCH);
  }
}

