import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {LoggerService} from 'app/services/logger/logger.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InventoryService} from '../services/inventory.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../services/util.service';
import {Subject} from 'rxjs';
import {InventorySystem} from '../models/inv-system.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {InventoryStorageLocationRef} from '../models/inventory-storage-location-ref.model';
import {LocationApiService} from '../services/location-api.service';
import {LocationService} from '../services/location.service';

@Component({
  selector: 'lc-inv-owners',
  templateUrl: './inv-owners.component.html'
})
export class InvOwnersComponent implements OnInit, OnDestroy {

  public gettingSystems: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('inventorySystemsDataWrapper', {static: true})
  public inventorySystemsDataWrapper: LcDataWrapperComponent;
  public inventorySystemsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'inventorySystemsDataWrapper',
    title: 'Inventory Systems',
    titleIcon: 'fa fa-cubes',
    dataFields: [
      {label: 'System Name', name: 'name', sortable: true, filterable: true, exportable: true},
      {label: 'Description', name: 'description', sortable: true, filterable: true, exportable: true},
      {label: 'Organization', name: 'nodeRef.name', sortable: true, filterable: true, exportable: true},
    ],
    showRefresh: true,
    exportSettings: {
      columns: [
        {
          header: 'System Name',
          fieldName: 'name'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'Organization',
          fieldName: 'nodeRef.name',
        },
        {
          header: 'Organization Identifier',
          fieldName: 'nodeRef.organizationIdentifier',
        },
        {
          header: 'Stock Ownership',
          fieldName: 'materialOwnershipType'
        },
        {
          header: 'Default Location',
          fieldName: 'defaultLocationRef.name',
        },
        {
          header: 'Leveling Method',
          fieldName: 'defaultLevelingMethod',
        },
        {
          header: 'Leveling Type',
          fieldName: 'defaultLevelingType'
        },
        {
          header: 'Leveling Days',
          fieldName: 'defaultInventoryDays'
        },
        {
          header: 'Status',
          fieldName: 'isRecordActiveFormatted',
        },
        {
          header: 'Valuation Method',
          fieldName: 'valuationMethod',
        },
        {
          header: 'Point Of Contact',
          fieldName: 'allContactInfo',
        }
      ],
      fileName: 'InventorySystems',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  public createInventorySystemElement: string = ElementConstants.INVENTORY_OWNER_CREATE;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private locationApiService: LocationApiService,
              public locationService: LocationService,
              public inventoryService: InventoryService,
              private navigationService: StateNavigationService,
              private loginService: LoginService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (!this.inventoryService.statusSelection) {
      this.inventoryService.statusSelection = this.inventoryService.ACTIVE;
    }
    this.refreshInventoryOwnersState();
    this.subscribeToRefreshInventoryOwnersData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public refreshInventoryOwnersState(): void {
    this.getInventorySystems(this.inventoryService.statusSelection);
  }

  public getInventorySystems(status: string): void {
    this.inventoryService.statusSelection = status;
    this.gettingSystems = true;
    this.locationService.inventorySystems = [];
    this.locationApiService.getInventorySystemsByStatus(status).pipe(
      finalize(() => {
        this.gettingSystems = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InventorySystem[]) => {
      this.locationService.processInventorySystems(this.utilService.sortByName(result, 'name'));
      if (this.inventorySystemsDataWrapper) {
        this.inventorySystemsDataWrapper.populateDataList(this.locationService.inventorySystems);
      }
    });
  }


  public goToSystemDetails(row) {
    this.setInventoryOwnerDetail(row);
  }

  private setInventoryOwnerDetail(row) {
    const inventorySystemId = row.id;
    this.locationService.getInventorySystemById(inventorySystemId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        const inventorySystem: InventorySystem = new InventorySystem(result);
        this.locationService.setSelectedSystem(new InventorySystem(inventorySystem));
        if (inventorySystem.nodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id) {
          this.navigationService.navigateToStateWithDataParameters(RouteConstants.ORGANIZATION_DETAILS_INVENTORY_OWNER_MANAGEMENT, {'defaultTab': 'defaultInventory'});
        } else {
          this.navigationService.navigateToStateWithDataParameters(RouteConstants.INVENTORY_OWNER_DETAILS, {mode: 'view'});
        }
      });
  }


  public goToAddSystem(): void {
    this.locationService.setSelectedSystem(new InventorySystem());
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.INVENTORY_OWNER_DETAILS, {mode: 'new'});
  }

  public onSearch(searchValue: string) {
    this.logger.debug(`onSearch() searchValue = ${searchValue}`);
  }

  public lcOnRefresh(refresh: string) {
    this.logger.debug(`refreshClick > ${refresh}`);
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.locationService.inventorySystems = allData || [];
  }

  public allDataUpdated(data: any[]): void {

  }

  public refreshButtonClicked(): void {
    this.refreshInventoryOwnersState();
  }

  public getHierarchy(inventoryStorageLocationRef: InventoryStorageLocationRef) {
    if (!inventoryStorageLocationRef || !inventoryStorageLocationRef.hierarchy) {
      return '';
    }
    return inventoryStorageLocationRef.hierarchy.startsWith('/') ? inventoryStorageLocationRef.hierarchy.substring(1) : inventoryStorageLocationRef.hierarchy;
  }

  private subscribeToRefreshInventoryOwnersData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.locationService.refreshInventorySystemsDataRequired$,
      this.refreshInventoryOwnersState.bind(this)
    );
  }
}
