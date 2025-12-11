import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {InventoryService} from '../../services/inventory.service';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {InvItemLocation} from '../../models/inv-item-location.model';
import {InvRecord} from '../../models/inv-record.model';
import {UtilService} from '../../../../services/util.service';
import {forkJoin, Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {InventoryStorageLocationRef} from '../../models/inventory-storage-location-ref.model';
import {InventoryStorageLocation} from '../../models/inventory-storage-location.model';
import {InvLocationTypeRef} from '../../models/inv-location-type-ref.model';
import {InvPlanning} from '../../models/inv-planning.model';
import {LocationService} from '../../services/location.service';
import {PlanningService} from '../../services/planning.service';
import {CurrentUserProfile} from '@lc-app-models';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'lc-inv-rec-loc-info',
  templateUrl: './inv-rec-loc-info.component.html'
})
export class InvRecLocInfoComponent implements OnInit, OnDestroy {

  public collapsed: boolean = false;
  public editInvItemLoc: InvItemLocation = null;
  public preEditInvItemLocation: Array<InvItemLocation> = [];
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
  public existingPrimaryLocation: InvItemLocation = new InvItemLocation();
  public createStorageLocation: string = ElementConstants.INVENTORY_ITEM_DETAILS_STORAGE_LOCATION_CREATE;
  public canCreateStorageLocation: boolean = false;
  public canSaveButtonBeEnabled: boolean = false;

  @ViewChild('invRecItemLocationForm') public invRecItemLocationForm: NgForm;
  @ViewChild('addItemLocationForm') public addItemLocationForm: NgForm;

  @ViewChild('itemLocationsDataWrapper', {static: true})
  public itemLocationsDataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'itemLocationsDataWrapper',
    title: 'Item Locations',
    filterSettings: {
      filterFields: [
        {name: 'isPrimaryLocation', label: 'Primary', selected: true},
        {name: 'locationRef.hierarchy', label: 'Location', selected: true},
        {name: 'locationRef.locationTypeRef.name', label: 'Type', selected: true},
        {name: 'unitOfInventory.sellerPackageUnit.name', label: 'Package', selected: this.inventoryService.canSortFilterForPacking},
        {name: 'locationTotalOnHandBalance.onHandQuantity', label: 'On Hand', selected: true},
        {name: 'inventoryPlanning.currentLevel', label: 'Level', selected: this.inventoryService.canSortFilterForPlanning},
        {name: 'inventoryPlanning.currentLevelType', label: 'Level Type', selected: this.inventoryService.canSortFilterForPlanning},
        {name: 'inventoryPlanning.currentReorder', label: 'Reorder', selected: this.inventoryService.canSortFilterForPlanning},
        {name: 'isResaleLocation', label: 'Resale', selected: true},
      ],
      placeholder: 'Filter...'
    },

    dataFields: [
      {label: 'Primary', name: 'isPrimaryLocation', sortable: true, filterable: true, exportable: true},
      {label: 'Location', name: 'locationRef.hierarchy', sortable: true, filterable: true, exportable: true},
      {label: 'Type', name: 'locationRef.locationTypeRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Package', name: 'unitOfInventory.sellerPackageUnit.name', sortable: this.inventoryService.canSortFilterForPacking,
        filterable: this.inventoryService.canSortFilterForPacking, exportable: this.inventoryService.canSortFilterForPacking},
      {label: 'On Hand', name: 'locationTotalOnHandBalance.onHandQuantity', sortable: true, filterable: true, exportable: true},
      {label: 'Level', name: 'inventoryPlanning.currentLevel', sortable: this.inventoryService.canSortFilterForPlanning,
        filterable: this.inventoryService.canSortFilterForPlanning, exportable: this.inventoryService.canSortFilterForPlanning},
      {label: 'Level Type', name: 'inventoryPlanning.currentLevelType', sortable: this.inventoryService.canSortFilterForPlanning,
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
          header: 'Level Type',
          fieldName: 'inventoryPlanning.currentLevelType'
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
    icon: 'fa-plus',
    tooltipSettings: {
      text: 'Create New Item Location',
      placement: 'top',
      ariaLabel: 'Create New Item Location'
    }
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
  {text: 'NON_STOCKED', value: 'Non-Stocked'}
  ];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              public inventoryService: InventoryService,
              public locationService: LocationService,
              public planningService: PlanningService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {

    this.wrapperSettings.headerButtons.push(this.createNewHeaderButton);
    if (!this.utilService.isNullOrEmpty(this.inventoryService.selectedInventoryRecord.inventorySystemRef)) {
      this.orgId = this.inventoryService.selectedInventoryRecord.inventorySystemRef.organizationId;
    }
    this.itemLocationsDataWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.itemLocations);

    if (this.permissionService.checkElements(this.createStorageLocation)) {
      this.canCreateStorageLocation = true;
    }

    this.subscribeToAddSupplier();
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

  public goToViewLocationDetails(inventoryItemLocation: InvItemLocation): void {
    this.inventoryService.setSelectedInventoryItemLocation(inventoryItemLocation);
    this.planningService.setSelectedInventoryPlanningRecord(new InvPlanning(inventoryItemLocation.inventoryPlanning));
    if (this.navigationService.isPreviousState(RouteConstants.INVENTORY_MANAGEMENT.name)) {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_LOC_DETAILS_FROM_INVENTORY_MANAGEMENT);
    } else {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_LOC_DETAILS);
    }
  }

  public dataDisplayUpdated(data) {
    this.inventoryService.selectedInventoryRecord.itemLocations = data;
  }

  public deleteLocation(itemLocation: InvItemLocation, beforeUpdateRec: InvRecord) {
    if (itemLocation.isPrimaryLocation && this.inventoryService.planningConfigurationOption === 'Item') {
      this.notificationService.errorMsg( `Cannot delete Primary Location`);
      return;
    }
    const locationId = itemLocation.itemLocationIdentifier;
    const locations = beforeUpdateRec.itemLocations;
    const planningRec = beforeUpdateRec.inventoryPlanning;
    this.inventoryService.removeItemLocation(this.inventoryService.selectedInventoryRecord.id, itemLocation.itemLocationIdentifier)
      .pipe(takeUntil(this.destroy$))
      .subscribe((invRecord: InvRecord) => {
        const index = locations.findIndex(location => location.itemLocationIdentifier === locationId);
        locations.splice(index, 1);
        beforeUpdateRec.itemLocations = locations;
        this.inventoryService.setSelectedInventoryRecord(invRecord);
        this.inventoryService.selectedInventoryRecord.inventoryPlanning = planningRec;
        this.inventoryService.selectedInventoryRecord.itemLocations = locations;
        if (this.itemLocationsDataWrapper) {
          this.itemLocationsDataWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.itemLocations);
        }
        this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
    });
  }

  public saveLocation(itemLocation: InvItemLocation) {
    this.isLoadingInvItemLocationData = true;
      this.inventoryService.saveItemLocationInfo(this.inventoryService.selectedInventoryRecord.id,
        itemLocation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((newInventoryRecord: InvRecord) => {
          if (this.inventoryService.planningConfigurationOption === 'Location') {
            this.updatePlanningRecord(newInventoryRecord, itemLocation.itemLocationIdentifier, itemLocation.inventoryPlanning);
          } else {
            const oldLocations = this.inventoryService.selectedInventoryRecord.itemLocations;
            const newLocations = newInventoryRecord.itemLocations;
            newLocations.forEach(newLocation => {
              oldLocations.forEach(oldLocation => {
                if (oldLocation.itemLocationIdentifier === newLocation.itemLocationIdentifier) {
                  newLocation.inventoryPlanning = oldLocation.inventoryPlanning;
                }
              });
            });
            this.itemLocationsDataWrapper.populateDataList(newInventoryRecord.itemLocations);
          }
          this.editInvItemLoc = null;
          this.isInvItemLocationEditable = false;
          this.isPrimarySelectedToChange = false;
          this.isLoadingInvItemLocationData = false;
        //  this.itemLocationsDataWrapper.populateDataList(newInventoryRecord.itemLocations);
          this.notificationService.successMsg(`The Inventory Item Location has been updated`);
        });
  }

  public isEditingThisRow(record: InvItemLocation): boolean {
    return this.editInvItemLoc && this.editInvItemLoc.itemLocationIdentifier === record.itemLocationIdentifier;
  }

  public editClicked(invItemLocation: InvItemLocation) {
    this.isInvItemLocationEditable = true;
    this.existingPrimaryLocation = new InvItemLocation();
    this.inventoryService.selectedInventoryRecord.itemLocations.forEach( itemLocation => {
      if (itemLocation.isPrimaryLocation) { // && itemLocation.itemLocationIdentifier !== invItemLocation.itemLocationIdentifier) {
        this.existingPrimaryLocation = itemLocation;
      }
    });

    this.preEditInvItemLocation = [];

    for (let i: number = 0; i < this.inventoryService.selectedInventoryRecord.itemLocations.length; i++) {
      this.preEditInvItemLocation.push(new InvItemLocation(this.inventoryService.selectedInventoryRecord.itemLocations[i]));
    }
    this.editInvItemLoc = invItemLocation;
    this.getStorageLocationRefs(this.orgId);
  }

  public cancelClicked() {
    if (this.preEditInvItemLocation.length > 1) {
      this.inventoryService.selectedInventoryRecord.itemLocations = [];
      for (let i: number = 0; i < this.preEditInvItemLocation.length; i++) {
        const invItemLoc = new InvItemLocation(this.preEditInvItemLocation[i]);
        this.inventoryService.selectedInventoryRecord.itemLocations.push(invItemLoc);
      }
    }

    this.preEditInvItemLocation = [];

    this.editInvItemLoc = null;
    this.isInvItemLocationEditable = false;
    this.isPrimarySelectedToChange = false;
  }

  public saveClicked(record: InvItemLocation) {

    const numberOfLocations = this.preEditInvItemLocation.length;
    const isEditingCurrentPrimaryLocation = this.existingPrimaryLocation.itemLocationIdentifier === record.itemLocationIdentifier;

    if (numberOfLocations === 1) {
      if (this.inventoryService.isItemPlanningConfiguration) {
        if (!record.isPrimaryLocation || !record.isResaleLocation) {
          this.notificationService.errorMsg( `Primary and Resale designation are required on single ITEM planning location`);
          return;
        }
      }
      if (this.inventoryService.isLocationPlanningConfiguration) {
        if (record.isPrimaryLocation && !record.isResaleLocation) {
          this.notificationService.errorMsg( `Resale designation is required on Primary Location`);
          return;
        }
      }
      if (this.isReorderValid(record)) {
        this.saveLocation(record);
        this.preEditInvItemLocation = [];
        return;
      }
    }

    if (numberOfLocations > 1) {
      if (record.isPrimaryLocation) {
        if (isEditingCurrentPrimaryLocation) {
          if (this.inventoryService.isItemPlanningConfiguration) {
            if (!record.isResaleLocation) {
              this.notificationService.errorMsg(`Resale designation is required on Primary location`);
              return;
            }
          }
          if (this.inventoryService.isLocationPlanningConfiguration) {
            if (record.isPrimaryLocation && !record.isResaleLocation) {
              this.notificationService.errorMsg(`Resale designation is required on Primary location`);
              return;
            }
          }
        }
        if (!isEditingCurrentPrimaryLocation) {
          if (!record.isResaleLocation) {
          }
        }
      }

      if (!record.isPrimaryLocation) {
        if (isEditingCurrentPrimaryLocation) {
          if (!record.isResaleLocation) {
            this.notificationService.errorMsg(`Cannot uncheck Resale on Primary location`);
            return;
          }
          if (this.inventoryService.isItemPlanningConfiguration) {
            this.notificationService.errorMsg(`Cannot uncheck Primary location`);
            return;
          }
          if (this.inventoryService.isLocationPlanningConfiguration) {
          }
        }
      }
    }
    if (this.isReorderValid(record)) {
      this.saveLocation(record);
      this.preEditInvItemLocation = [];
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
    this.isInvItemLocationEditable =  false;
    this.canSaveButtonBeEnabled = false;
  }

  public saveNewInvItemLocation() {
    this.isLoadingInvItemLocationData = true;
    if (this.isReorderValid(this.editInvItemLoc)) {
      const planningRec = this.editInvItemLoc.inventoryPlanning;
      this.inventoryService.addNewItemLocation(this.inventoryService.selectedInventoryRecord.id, this.editInvItemLoc)
        .pipe(takeUntil(this.destroy$))
        .subscribe((invRec: InvRecord) => {
          let newLocationIdentifier: string = '';
          if (!this.utilService.isStringNullOrEmpty(this.editInvItemLoc.locationRef.name)) {
            for (const location of invRec.itemLocations) {
              if (location.locationRef.name === this.editInvItemLoc.locationRef.name) {
                newLocationIdentifier = location.itemLocationIdentifier;
                break;
              }
            }
          }

          // copy InventoryPlanning objects from the existing InvRec to the new one, so they are not lost
          this.inventoryService.selectedInventoryRecord.itemLocations.forEach(function (location) {
            invRec.itemLocations.forEach(invRecLocation => {
              if (location.itemLocationIdentifier === invRecLocation.itemLocationIdentifier) {
                invRecLocation.inventoryPlanning = new InvPlanning(location.inventoryPlanning);
              }
            });
          });

          this.inventoryService.setSelectedInventoryRecord(invRec);
          this.createOrUpdatePlanning(invRec, newLocationIdentifier, planningRec);
          this.editInvItemLoc = null;
          this.isInvItemLocationNew = false;
          this.isLoadingInvItemLocationData = false;
          this.notificationService.successMsg(`The Inventory Item Location has been created`);

        }, error => {
          this.logger.error(`Error Creating a New Item Location: ${error}`);
        });
    }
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

    this.canSaveButtonBeEnabled = true;
    // Marking the form dirty call doesn't get set if location is already in the list. Need to set it here.
    this.addItemLocationForm.controls['Location'].markAsDirty();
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
    }
  }

  public onHeaderButtonClicked(actionId: string): void {
    if (actionId === 'Create New') {
      this.cancelClicked();  // cancel editing of any item location that might be in edit mode
      this.editInvItemLoc = new InvItemLocation();
      this.editInvItemLoc.locationRef = new InventoryStorageLocationRef();
      this.editInvItemLoc.locationRef.locationTypeRef = new InvLocationTypeRef();
      this.editInvItemLoc.inventoryPlanning = new InvPlanning();
      this.isInvItemLocationNew = true;
      this.addNewInvItemLocation();
    }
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

  public createOrUpdatePlanning(record: InvRecord, newLocationIdentifier: string, planningRec: InvPlanning) {
    this.planningService.createOrUpdatePlanningRecord(record.id, newLocationIdentifier, planningRec)
      .pipe(takeUntil(this.destroy$))
      .subscribe( (result: InvPlanning) => {
        if (this.inventoryService.planningConfigurationOption === 'Item') {
          record.inventoryPlanning = result;
          record.itemLocations.forEach(function (location) {  // apply the newly added planning rec to the new item
            if (location.itemLocationIdentifier === newLocationIdentifier) {
              location.inventoryPlanning = new InvPlanning(result);
            }
          });
        } else if (this.inventoryService.planningConfigurationOption === 'Location') {
          record.inventoryPlanning = new InvPlanning();
          record.itemLocations.forEach(function (location) {  // apply the newly added planning rec to the new item
            if (location.itemLocationIdentifier === newLocationIdentifier) {
              location.inventoryPlanning = new InvPlanning(result);
            }
          });
        }

        this.inventoryService.setSelectedInventoryRecord(record);
        if (this.itemLocationsDataWrapper) {
          this.itemLocationsDataWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.itemLocations);
        }
        this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
      });
  }

  public updatePlanningRecord(newInventoryRecord: InvRecord, itemLocationIdentifier: string, planningRec: InvPlanning) {
    this.planningService.updatePlanningRecord(planningRec)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result: InvPlanning) => {
        const oldLocations = this.inventoryService.selectedInventoryRecord.itemLocations;
        const newLocations = newInventoryRecord.itemLocations;
        this.inventoryService.selectedInventoryRecord.inventoryPlanning = new InvPlanning();
        newLocations.forEach(newLocation => {
          if (newLocation.itemLocationIdentifier === itemLocationIdentifier ) {
            newLocation.inventoryPlanning = new InvPlanning(result);
          } else {
            oldLocations.forEach( oldLocation => {
              if (oldLocation.itemLocationIdentifier === newLocation.itemLocationIdentifier) {
                newLocation.inventoryPlanning = oldLocation.inventoryPlanning;
              }
            });
          }
        });
        this.inventoryService.selectedInventoryRecord = newInventoryRecord;
        if (this.itemLocationsDataWrapper) {
          this.itemLocationsDataWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.itemLocations);
        }
        this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
      });
  }

  public createLocation() {
    this.locationService.storageLocationAdd = true;  // to show the Create form
    const currentUser: CurrentUserProfile = this.loginService.getCurrentUser();
    if (currentUser.profile.currentNodeRef && currentUser.profile.currentNodeRef.id) {
      this.locationService.getInventorySystemByNodeId (currentUser.profile.currentNodeRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(system => {
          this.locationService.getStorageLocationById(system.defaultLocationRef.parentId)
            .pipe(takeUntil(this.destroy$))
            .subscribe(result => {
              this.locationService.selectedStorageLocation = result;
              this.locationService.setStorageLocationCopy(true);

              // enable active and allowItemStorage by default
              this.locationService.storageLocationCopy.isActive = true;
              this.locationService.storageLocationCopy.allowItemStorage = true;

              this.inventoryService.getInventoryRecordsByLocation(this.locationService.selectedStorageLocation.id)
                .pipe(takeUntil(this.destroy$))
                .subscribe(result => {
                  this.inventoryService.setInventoryRecordsAtSelectedLocation(result);

                  this.navigationService.navigateToStateWithDataParameters(RouteConstants.INVENTORY_REC_NEW_LOCATION, {'fromItemDetails': true}, false);
                });

            });

        });
    }

  }

  private setStorageLocation() {
    if (this.locationService.selectedStorageLocation.allowItemStorage) {
      // only show this new location back on the new Location dropdown, if it was created with allowItemStorage=true.
      // Only Locations that allow item storage are listed in that dropdown
      const storageLocation: InventoryStorageLocationRef = new InventoryStorageLocationRef();
      storageLocation.hierarchy = this.locationService.selectedStorageLocation.hierarchy;
      storageLocation.id = this.locationService.selectedStorageLocation.id;
      storageLocation.locationTypeRef = this.locationService.selectedStorageLocation.locationTypeRef;
      storageLocation.name = this.locationService.selectedStorageLocation.name;
      storageLocation.parentId = this.locationService.selectedStorageLocation.parentId;
      if (!this.existsInItemLocation(storageLocation.hierarchy)) {
        this.addItemLocationForm.controls['Location'].markAsDirty();  // mark the Location dropdown as dirty, so that Save button is enabled
        this.canSaveButtonBeEnabled = true;
        this.storageLocationOptions.push(storageLocation);
        const option: any = { name: storageLocation.hierarchy, locationId: storageLocation.id };
        this.storageAreasLocationOptions.push(option);
        this.getSelectedStorageAreaLocation(option);  // set the new location as the default value in the dropdown
      }
    }
  }

  private subscribeToAddSupplier() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.locationService.storageLocationAdd$,
      this.setStorageLocation.bind(this));
  }

  private isReorderValid(record: InvItemLocation) {
    let valid: boolean = true;
    if (record.inventoryPlanning?.currentReorder === 0 && record.inventoryPlanning?.currentLevel === 0) {
      valid = true;
    } else if (record.inventoryPlanning.currentReorder >= record.inventoryPlanning.currentLevel) {
      this.notificationService.errorMsg('The Reorder value must be less that the Level');
      valid = false;
    }
    return valid;
  }

}
