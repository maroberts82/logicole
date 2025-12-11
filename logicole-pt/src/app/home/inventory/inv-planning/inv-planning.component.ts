import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {InvRecord} from '../models/inv-record.model';
import {InventorySystem} from '../models/inv-system.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {InventoryService} from '../services/inventory.service';
import {NotificationService} from '@lc-services/*';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';
import {LocationService} from '../services/location.service';
import {PlanningService} from '../services/planning.service';

@Component({
  selector: 'lc-inv-planning',
  templateUrl: 'inv-planning.component.html'
})
export class InvPlanningComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  private componentName: string = 'Inventory Planning';

  public inventoryOwners: InventorySystem[] = [];
  public searchingForInventoryOwners: boolean = false;

  public gettingInventoryRecords: boolean = false;

  public collapsedInventoryRecordFlags: Array<boolean> = [];

  @ViewChild(LcDataWrapperComponent, {static: true})
  public dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id : 'inventoryPlanningWrapper',
    title: '', // Will update title after search
    filterSettings: {
      placeholder: 'Filter inventory',
      fields: [
        'longItemDescription',
        'itemId',
        'enterpriseProductIdentifier',
        'inventoryOwnerRef.name'
      ]
    },
    sortSettings: {
      sortFields: [
        {name: 'longItemDescription', label: 'Description'},
        {name: 'itemId', label: 'Item ID'},
        {name: 'inventoryOwnerRef.name', label: 'Owner'}
      ],
      defaultSortField: 'longItemDescription',
      sortDirection: ''
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public inventoryService: InventoryService,
              private planningService: PlanningService,
              public locationService: LocationService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.logger.info(this.componentName + ' component - start');
    this.getOwners();
  }

  private getOwners() {
    this.searchingForInventoryOwners = true;
    this.locationService.getInventorySystems()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result: Array<InventorySystem>) => {
      this.searchingForInventoryOwners = false;
      this.inventoryOwners = result;
      this.locationService.selectedInventorySystem = this.inventoryOwners[0];
      this.getRecommendedLevelChanges();
    }, error => {
      this.logger.error(`getOwners() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Inventory Owners');
      this.searchingForInventoryOwners = false;
    });
  }

  public compareInventoryOwnersById(o1: InventorySystem, o2: InventorySystem) {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  public iconChange(i) {
    this.collapsedInventoryRecordFlags[i] = !this.collapsedInventoryRecordFlags[i];
  }

  // This is for the expanding and collapsing icons
  public setCollapsedFlags() {
    this.collapsedInventoryRecordFlags = [];
    for (let i = 0; i < this.inventoryService.getCurrentInventorySearchResults().length; i++) {
      this.collapsedInventoryRecordFlags.push(true);
    }
  }

  // This is to uncollapse any div that might be open, for some reason any that were open stayed open
  // when viewing 'All Inventory Records' even though the list changes
  private collapseInventoryRecords() {
    for (let i = 0; i < this.collapsedInventoryRecordFlags.length; i++) {
      // TODO: Find an angular way of doing this, jquery may not always be available.  Look at the search facets, there is a collapse there.
      // $('#collapseviewInventoryRecords' + i).removeClass('show');
    }
  }

  public getRecommendedLevelChanges() {
    this.gettingInventoryRecords = true;
    this.planningService.getRecommendedLevelChanges(this.locationService.selectedInventorySystem.nodeRef.id).then(result => {
      this.logger.debug(`getRecommendedLevelChanges() - result = ${result}`);
      this.gettingInventoryRecords = false;

      // Update wrapper title
      // this.wrapperSettings.title = `Inventory Owner: ${this.inventoryService.currentInventorySearchResults[0].inventoryOwnerRef.name}`;

      this.wrapperSettings.title = 'Recommended Level Changes';
      this.dataWrapper.populateDataList(this.inventoryService.recommendedLevelChanges);
      this.setCollapsedFlags();
    }, error => {
      this.logger.debug(`getRecommendedLevelChanges() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Recommended Level Changes');
      this.gettingInventoryRecords = false;
    });
  }

  public goToDetails(inventoryRecord: InvRecord) {
    this.logger.debug(`goToDetails - inventoryRecord = ${JSON.stringify(inventoryRecord)}`);
    this.inventoryService.setSelectedInventoryRecord(inventoryRecord);
    this.navigationService.navigateTo(RouteConstants.INVENTORY_PLANNING_DETAILS);
  }

  public dataDisplayUpdated(data) {
    this.logger.debug(`dataDisplayUpdated - data = ${JSON.stringify(data)}`);
    this.inventoryService.recommendedLevelChanges = data;
  }
}
