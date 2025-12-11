import {Component, OnInit, OnDestroy, ViewChild} from '@angular/core';
import {InventoryService} from '../../services/inventory.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {InvItemLocation} from '../../models/inv-item-location.model';
import {InvRecord} from '../../models/inv-record.model';
import {UtilService} from '../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {InventoryStorageLocationRef} from '../../models/inventory-storage-location-ref.model';
import {InventoryStorageLocation} from '../../models/inventory-storage-location.model';
import {InvLocationTypeRef} from '../../models/inv-location-type-ref.model';
import {InvPlanning} from '../../models/inv-planning.model';
import {LocationService} from '../../services/location.service';

@Component({
  selector: 'lc-inv-rec-loc-accountability-info',
  templateUrl: './inv-rec-loc-accountability-info.component.html'
})
export class InvRecLocAccountabilityInfoComponent implements OnInit, OnDestroy {

  public collapsed: boolean = false;
  public collapsedLocationFlags: Array<boolean> = [];
  public selectedInventoryRecord: InvRecord;
  public editInvItemLoc: InvItemLocation = null;
  public editInvItemLocation: Array<InvItemLocation>;
  public preEditInvItemLocation: Array<InvItemLocation>;
  public isInvItemLocationEditable: boolean = false;
  public isLoadingInvItemLocationData: boolean = false;
  public loadingLocations: boolean = false;
  public storageLocationOptions: InventoryStorageLocationRef[] = [];
  public storageAreasLocationOptions: Array<any> = [];
  public isReadOnly: boolean = true;
  public parentId: string = '';
  public isPrimarySelectedToChange: boolean = false;
  public isInvItemLocationNew: boolean = false;
  public orgId: string = '';
  public previousPrimaryCheck: boolean = false;
  public existingPrimaryLocation: InvItemLocation = new InvItemLocation();
  public isPrimary: boolean = false;
  public isEditingThisRow: boolean = false;
  public collapseLocation: boolean = true;
  public activeIndex: number = 0;

  @ViewChild('invRecItemLocationForm', { static: false }) public invRecItemLocationForm: NgForm;

  @ViewChild(LcDataWrapperComponent, {static: true})
  public itemLocationsDataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'itemLocationsDataWrapper',
    title: 'Item Locations',
    filterSettings: {
      filterFields: [
        {name: 'locationRef.hierarchy', label: 'Location', selected: true},
        {name: 'isPrimaryLocation', label: 'Primary', selected: true},
        {name: 'locationRef.locationTypeRef.name', label: 'Type', selected: true},
        {name: 'unitOfInventory.sellerPackageUnit.name', label: 'Package', selected: this.inventoryService.canSortFilterForPacking},
        {name: 'locationTotalOnHandBalance.onHandQuantity', label: 'On Hand', selected: true},
        {name: 'inventoryPlanning.currentLevel', label: 'Level', selected: this.inventoryService.canSortFilterForPlanning},
        {name: 'inventoryPlanning.currentReorder', label: 'Reorder', selected: this.inventoryService.canSortFilterForPlanning},
        {name: 'isResaleLocation', label: 'Resale', selected: true},
      ],
      placeholder: 'Filter...'
    },

    dataFields: [
      {label: 'Location', name: 'locationRef.hierarchy', sortable: true, filterable: true, exportable: true},
      {label: 'Primary', name: 'isPrimaryLocation', sortable: true, filterable: true, exportable: true},
      {label: 'Type', name: 'locationRef.locationTypeRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Package', name: 'unitOfInventory.sellerPackageUnit.name', sortable: this.inventoryService.canSortFilterForPacking,
        filterable: this.inventoryService.canSortFilterForPacking, exportable: this.inventoryService.canSortFilterForPacking},
      {label: 'On Hand', name: 'locationTotalOnHandBalance.onHandQuantity', sortable: true, filterable: true, exportable: true},
      {label: 'Level', name: 'inventoryPlanning.currentLevel', sortable: this.inventoryService.canSortFilterForPlanning,
        filterable: this.inventoryService.canSortFilterForPlanning, exportable: this.inventoryService.canSortFilterForPlanning},
      {label: 'Reorder', name: 'inventoryPlanning.currentReorder', sortable: this.inventoryService.canSortFilterForPlanning,
        filterable: this.inventoryService.canSortFilterForPlanning, exportable: this.inventoryService.canSortFilterForPlanning},
      {label: 'Resale', name: 'isResaleLocation', sortable: true, filterable: true, exportable: true}

    ],
    showRefresh: false,
    exportSettings: {
      columns: [
        {
          header: 'Location',
          fieldName: 'locationRef.hierarchy'
        },
        {
          header: 'Primary',
          fieldName: 'isPrimaryLocation'
        },
        {
          header: 'Type',
          fieldName: 'locationRef.locationTypeRef.name'
        },
        {
          header: 'Package',
          fieldName: 'unitOfInventory.sellerPackageUnit.name'
        },
        {
          header: 'On Hand',
          fieldName: 'locationTotalOnHandBalance.onHandQuantity'
        },
        {
          header: 'Level',
          fieldName: 'inventoryPlanning.currentLevel'
        },
        {
          header: 'Reorder',
          fieldName: 'inventoryPlanning.currentReorder'
        },
        {
          header: 'Resale',
          fieldName: 'isResaleLocation'
        }
      ],
      fileName: 'inventoryItemLocations',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    isCollapsible: true,
    headerButtons: []
  };

  private createNewHeaderButton: LcHeaderButton = {
    text: 'New',
    actionId: 'Create New',
    icon: 'fa-plus'
  };

  public invTransferDirectionCollection: Array<any> = [
  {text: 'IN', value: 'In'},
  {text: 'OUT', value: 'Out'},
  {text: 'IN_AND_OUT', value: 'In and Out'}
  ];

  public levelingMethodCollection: Array<any> = [
  {text: 'DAYS_OF_STOCK', value: 'Days of Stock'},
  {text: 'WILSON_EOQ', value: 'Wilson EOQ'},
  {text: 'STD_ALGORITHM', value: 'STD Algorithm'}
  ];

  public levelingTypeCollection: Array<any> = [
  {text: 'SYSTEM', value: 'System'},
  {text: 'MANUAL', value: 'Manual'},
  {text: 'NON_STOCKED', value: 'Non-Stocked'},
  {text: 'STOCKED', value: 'Stocked'},
  {text: 'ALL', value: 'All'}
  ];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public inventoryService: InventoryService,
              public locationService: LocationService,
              public utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.wrapperSettings.headerButtons.push(this.createNewHeaderButton);

    if (!this.utilService.isNullOrEmpty(this.inventoryService.selectedInventoryRecord.inventorySystemRef)) {
      this.orgId = this.inventoryService.selectedInventoryRecord.inventorySystemRef.organizationId;
    }
    this.itemLocationsDataWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.itemLocations);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();

  }


  public refreshSelectedInventoryRecord() {
   this.inventoryService.doInventorySearch().then(result => {
      this.inventoryService.selectedInventoryRecord = new InvRecord(this.inventoryService.selectedInventoryRecord);
    }, error => {
      this.notificationService.errorMsg('Error fetching the Inventory Records');
    });
  }

  public setToPrimaryLocation(inventoryItemLocation: InvItemLocation,
                              previousValue: boolean, changedValue: boolean): void {
   if (previousValue !== changedValue) {
      this.inventoryService.setItemLocationToPrimary(
        this.inventoryService.selectedInventoryRecord.id,
        inventoryItemLocation.itemLocationIdentifier).then(result => {
        this.inventoryService.setSelectedInventoryRecord(result);
        if (this.itemLocationsDataWrapper) {
          this.itemLocationsDataWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.itemLocations);
        }
      }, error => {
        this.logger.error(`Error setting Inventory Record Item Location to Primary: ${error}`);
      });
    }
  }

  public dataDisplayUpdated(data) {
    this.inventoryService.selectedInventoryRecord.itemLocations = data;
  }

  public deleteLocation(itemLocation: InvItemLocation) {
    this.inventoryService.removeItemLocation(this.inventoryService.selectedInventoryRecord.id, itemLocation.itemLocationIdentifier)
      .pipe(takeUntil(this.destroy$))
      .subscribe((invRecord: InvRecord) => {
        this.inventoryService.setSelectedInventoryRecord(invRecord);
        if (this.itemLocationsDataWrapper) {
          this.itemLocationsDataWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.itemLocations);
        }
        this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
    });
  }

  public saveLocation(itemLocation: InvItemLocation) {
    this.isLoadingInvItemLocationData = true;
   //  this.setToPrimaryLocation(itemLocation, this.previousPrimaryCheck, itemLocation.isPrimaryLocation);
      this.inventoryService.saveItemLocationInfo(this.inventoryService.selectedInventoryRecord.id,
        itemLocation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((invRecord: InvRecord) => {
          this.inventoryService.setSelectedInventoryRecord(invRecord);
          if (this.itemLocationsDataWrapper) {
            this.itemLocationsDataWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.itemLocations);
          }
          this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
          this.editInvItemLoc = null;
          this.isInvItemLocationEditable = false;
          this.isPrimarySelectedToChange = false;
          this.isLoadingInvItemLocationData = false;
          this.notificationService.successMsg(`The Inventory Item Location has been updated`);
        });
  }

  public editClicked(invItemLocation: InvItemLocation) {
    this.isInvItemLocationEditable = true;
    this.existingPrimaryLocation = new InvItemLocation();
    this.inventoryService.selectedInventoryRecord.itemLocations.forEach( itemLocation => {
      if (itemLocation.isPrimaryLocation && itemLocation.itemLocationIdentifier !== invItemLocation.itemLocationIdentifier) {
        this.existingPrimaryLocation = itemLocation;
      }
    });
    this.previousPrimaryCheck = invItemLocation.isPrimaryLocation;

    this.preEditInvItemLocation = [];
    this.editInvItemLocation = [];

    for (let i: number = 0; i < this.inventoryService.selectedInventoryRecord.itemLocations.length; i++) {
      this.preEditInvItemLocation.push(new InvItemLocation(this.inventoryService.selectedInventoryRecord.itemLocations[i]));
      this.editInvItemLocation.push(this.inventoryService.selectedInventoryRecord.itemLocations[i]);
    }
    this.editInvItemLoc = invItemLocation;
    this.getStorageLocationRefs(this.orgId);
  }

  public cancelClicked() {
    this.inventoryService.selectedInventoryRecord.itemLocations = [];
    for (let i: number = 0; i < this.preEditInvItemLocation.length; i++) {
      const invItemLoc = new InvItemLocation(this.preEditInvItemLocation[i]);
      this.inventoryService.selectedInventoryRecord.itemLocations.push(invItemLoc);
    }
    this.refreshSelectedInventoryRecord();
    if (this.itemLocationsDataWrapper) {
      this.itemLocationsDataWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.itemLocations);
    }
    this.editInvItemLoc = null;
    this.isInvItemLocationEditable = false;
    this.isPrimarySelectedToChange = false;
  }

  public saveClicked(record: InvItemLocation) {
    if (!this.existingPrimaryLocation.isPrimaryLocation ||
      (this.existingPrimaryLocation.isPrimaryLocation && !this.isPrimarySelectedToChange
      && (record.isResaleLocation || !record.isResaleLocation))) {
      this.saveLocation(record);
    } else {
      this.notificationService.errorMsg( `Primary Location already exists cannot save Item Location.`);
    }

  }

  public isEditingAnyRow(): boolean {
    return this.editInvItemLoc !== null;
  }

  public addNewInvItemLocation() {
    this.getStorageLocationRefs(this.orgId);
  }

  public cancelNewInvItemLocation() {
    this.editInvItemLoc = null;
    this.isInvItemLocationNew = false;
  }
  public saveNewInvItemLocation() {
    this.isLoadingInvItemLocationData = true;
      this.inventoryService.addNewItemLocation(this.inventoryService.selectedInventoryRecord.id, this.editInvItemLoc)
        .pipe(takeUntil(this.destroy$))
        .subscribe((invRec: InvRecord) => {
          this.inventoryService.setSelectedInventoryRecord(invRec);
          if (this.itemLocationsDataWrapper) {
            this.itemLocationsDataWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.itemLocations);
          }
          this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
        this.editInvItemLoc = null;
        this.isInvItemLocationNew = false;
        this.isLoadingInvItemLocationData = false;
        this.notificationService.successMsg(`The Inventory Item Location has been created`);

      }, error => {
        this.logger.error(`Error Creating a New Item Location: ${error}`);
      });
  }
  public addingNewInvItemLocation(): boolean {
    return !this.isInvItemLocationNew;
  }

  public onCheckboxChangeForResell(isSelected: boolean) {
    if (this.isInvItemLocationEditable || this.isInvItemLocationNew) {
      this.editInvItemLoc.isResaleLocation = isSelected;
    }
  }

  public getStorageLocationRefs(id: string) {
    this.storageLocationOptions = [];
    this.storageAreasLocationOptions = [];
    this.loadingLocations = true;
        this.locationService.getStorageLocationsByOrgId(id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(result => {
          for (let i: number = 0; i < result.length; i++) {
          const storageLocation: InventoryStorageLocationRef = new InventoryStorageLocationRef();
          storageLocation.hierarchy = result[i].hierarchy;
          storageLocation.id = result[i].id;
          storageLocation.locationTypeRef = result[i].locationTypeRef;
          storageLocation.name = result[i].name;
          storageLocation.parentId = result[i].parentId;
            if (!this.existsInItemLocation(storageLocation.hierarchy)) {
               this.storageLocationOptions.push(storageLocation);
               this.storageAreasLocationOptions.push({
                 name: storageLocation.hierarchy,
                 locationId: storageLocation.id
               });
            }
          }
        this.loadingLocations = false;
      });
  }

  public getSelectedStorageAreaLocation(storageAreaLocation: any) {
    for (let i: number = 0; i < this.storageAreasLocationOptions.length; i++) {
      if (this.storageAreasLocationOptions[i].name === storageAreaLocation) {
        storageAreaLocation = this.storageAreasLocationOptions[i];
        break;
      }
    }
    for (let j: number = 0; j < this.storageLocationOptions.length; j++) {
      if (this.storageLocationOptions[j].id === storageAreaLocation.locationId) {
        const storageLocation = this.storageLocationOptions[j];
        this.setLocationInfo(storageLocation);
        break;
      }
    }
  }

  public setLocationInfo(invStorageLocation: InventoryStorageLocationRef) {
      this.locationService.getStorageLocationById(invStorageLocation.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((result: InventoryStorageLocation) => {
          this.editInvItemLoc.isActive = result.isActive ? result.isActive : false;
          this.editInvItemLoc.isLocked = result.isLocked ? result.isLocked : false;
          this.editInvItemLoc.locationRef.name = result.name;
          this.editInvItemLoc.locationRef.id = result.id;
          this.editInvItemLoc.locationRef.hierarchy = result.hierarchy;
          this.editInvItemLoc.locationRef.parentId = result.parentId;
          this.editInvItemLoc.locationRef.locationTypeRef = new InvLocationTypeRef(result.locationTypeRef);
        }, error => {
          this.logger.error(`Error getting the Item Location Record: ${error}`);
        });
  }

  public onCheckBoxChangeForPrimaryLocation(isSelected: boolean) {
    if (this.isInvItemLocationEditable) {
      this.isPrimarySelectedToChange = isSelected;
      this.editInvItemLoc.isPrimaryLocation = isSelected;
    }
  }

  public onHeaderButtonClicked(actionId: string): void {
    if (actionId === 'Create New') {
      this.editInvItemLoc = new InvItemLocation();
      this.editInvItemLoc.locationRef = new InventoryStorageLocationRef();
      this.editInvItemLoc.locationRef.locationTypeRef = new InvLocationTypeRef();
      this.editInvItemLoc.inventoryPlanning = new InvPlanning();
      this.isInvItemLocationNew = true;
      this.addNewInvItemLocation();
    }
  }

  public goToViewLocationDetails(inventoryItemLocation: InvItemLocation, index): void {
    this.inventoryService.setSelectedInventoryItemLocation(inventoryItemLocation);
    for (let i = 0; i < this.inventoryService.selectedInventoryRecord.itemLocations.length; i++) {
      if (i === index) {
        this.inventoryService.collapsedLocationFlags[i] = false;
      } else {
        this.inventoryService.collapsedLocationFlags[i] = true;
      }
    }
  }

  public iconChange(index, invRecItemLocation) {
    this.inventoryService.setSelectedInventoryItemLocation(invRecItemLocation);
    for (let i = 0; i < this.inventoryService.selectedInventoryRecord.itemLocations.length; i++) {
      this.collapsedLocationFlags[i] = !this.collapsedLocationFlags[i];
      // this.inventoryService.collapsedLocationFlags[i] = true;
      this.inventoryService.selectedInventoryRecord.itemLocations[i].selected = false;
      if (i === index) {
        this.inventoryService.selectedInventoryRecord.itemLocations[i].selected = true;
        this.inventoryService.collapsedLocationFlags[i] = false;
      }
    }
    invRecItemLocation.itemStorage[0].selected = true;
  }

  public existsInItemLocation(locationName: string): boolean {
    let doesExist = false;
    this.inventoryService.selectedInventoryRecord.itemLocations.forEach( location => {
      if (locationName === location.locationRef.hierarchy) {
        doesExist = true;
      }
    });
    return doesExist;
  }
}
