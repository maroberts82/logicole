import {Component, Input, OnChanges, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcMessageBoxComponent, LcSearchFiltersComponent} from '@lc-common-components';
import {AssemblageService} from '../../services/assemblage.service';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {AssemblageItem} from '../../models/assemblage-item.model';
import {InvStratificationRef} from '../../../inventory/models/inv-stratification-ref.model';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {Subject} from 'rxjs';
import {InventoryStorageLocationRef} from '../../../inventory/models/inventory-storage-location-ref.model';
import {LocationApiService} from '../../../inventory/services/location-api.service';
import {InvItemLocation} from '../../../inventory/models/inv-item-location.model';
import {InvRecord} from '../../../inventory/models/inv-record.model';
import {InventoryService} from '../../../inventory/services/inventory.service';
import {InventoryApiService} from '../../../inventory/services/inventory-api.service';
import {InvItemStorage} from '../../../inventory/models/inv-item-storage.model';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {Assemblage} from '../../models/assemblage.model';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {InvGainType} from '../../../inventory/models/inv-gain-type.model';
import {AccountabilityApiService} from '../../../inventory/services/accountability-api.service';
import {InvAccountabilityLog} from '../../../inventory/models/inv-accountability-log.model';
import {InvAccountabilityRecord} from '../../../inventory/models/inv-accountability-record.model';
import {InvLossType} from '../../../inventory/models/inv-loss-type.model';
import {BusinessEventTypeAssemblageEnum} from '../../constants/business-event-type-assemblage.enum';

import {MessageBoxConfiguration} from '@lc-app-models';
import {InvDestructionMethod} from '../../../inventory/models/inv-destruction-method.model';
import {AssemblageBusinessEventInfo} from '../../models/assemblage-business-event-info.model';
import {AssemblageItemExpirationType} from '../../constants/assemblage-item-expiration-type.enum';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';


@Component({
  selector: 'lc-assemblage-locations',
  templateUrl: './assemblage-locations.component.html',
  styleUrls: ['./assemblage-locations.component.scss']
})
export class AssemblageLocationsComponent implements OnInit, OnChanges {
  public areResultsLoading: boolean = false;

  public minQuantityValue: number = 1;
  public minQuantityValueZero: number = 0;
  public maxQuantityValue: number = 9999999999;
  public loadingStratificationRefs: boolean = false;
  public stratificationRef: InvStratificationRef[];
  public loadingStorageAreaLocations: boolean = false;
  public inventoryStorageLocationRef: InventoryStorageLocationRef[];
  public originalLocation: InvItemLocation;
  public newAdd: boolean = false;
  public isEquipment: boolean = false;
  public isTransfer: boolean = false;
  public isDestruction: boolean = false;
  public index: number = -1;
  public invRecord: InvRecord = new InvRecord();
  public split: InvItemLocation;
  public merge: boolean = false;
  public originalAllAssemblageLocationSearchSummaries: Array<InvItemLocation> = [];
  public searchInput: string = '';
  public searchButtonClicked: boolean = false;
  public selectedDestinationAssemblage: Assemblage;
  public loadingGainTypes: boolean = false;
  public gainCode: InvGainType[] = [];
  public gain: boolean = false;
  public loadingLossTypes: boolean = false;
  public lossCode: InvGainType[] = [];
  public loss: boolean = false;
  public origOnHand: number = -1;
  public lossDelete: boolean = false;
  public quantityDifference: number = 0;
  public incompleteFlagWarningMessages: string[] = [];
  public loadingDestructionMethods: boolean = false;
  public destructionMethods: InvDestructionMethod[];
  public today: Date;
  public incomplete: boolean = true;
  public expirationDateRequired: boolean = false;
  public confirmMessage: string;
  public yesNoAction: string = '';
  private locationToDelete: InvItemLocation = new InvItemLocation();

  @Input() public assemblageItem: AssemblageItem = new AssemblageItem();

  @ViewChild('assemblageLocationsWrapper')
  public assemblageLocationsWrapperComponent: LcDataWrapperComponent;
  public assemblageLocationsWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageLocationsWrapper',
    title: 'Item Locations',
    showRefresh: false,
    dataFields: [
      {name: 'assemblageItemStorageDisplay.incompleteFlag', label: 'Incomplete', filterable: false, sortable: false, exportable: true},
      {name: 'locationRef.hierarchy', label: 'Location', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.onHandQty', label: 'On Hand', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.stratificationRef.name', label: 'Stratification', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.lotNumber', label: 'Lot Number', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.manufacturerName', label: 'Manufacturer Name', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.manufacturerDate', label: 'Manufacturer Date', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.expirationDate', label: 'Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.revisedExpirationDate', label: 'Revised Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.authorityForExtension', label: 'Authority For Extension', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.emergencyUseAuthorization', label: 'EmergencyUseAuthorization', filterable: true, sortable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {header: 'Incomplete Flag', fieldName: 'assemblageItemStorageDisplay.incompleteFlag'},
        {header: 'Location', fieldName: 'locationRef.hierarchy'},
        {header: 'On Hand', fieldName: 'assemblageItemStorageDisplay.onHandQty'},
        {header: 'Stratification', fieldName: 'assemblageItemStorageDisplay.stratificationRef.name'},
        {header: 'Lot Number', fieldName: 'assemblageItemStorageDisplay.lotNumber'},
        {header: 'Manufacturer Name', fieldName: 'assemblageItemStorageDisplay.manufacturerName'},
        {header: 'Manufacturer Date', fieldName: 'assemblageItemStorageDisplay.manufacturerDate'},
        {header: 'Expiration Date', fieldName: 'assemblageItemStorageDisplay.expirationDate'},
        {header: 'Revised Expiration Date', fieldName: 'assemblageItemStorageDisplay.revisedExpirationDate'},
        {header: 'Authority For Extension', fieldName: 'assemblageItemStorageDisplay.authorityForExtension'},
        {header: 'Emergency Use Authorization', fieldName: 'assemblageItemStorageDisplay.emergencyUseAuthorization'}
      ],
      generateHeaders: true,
      fileName: 'assemblageLocations',
      exportAsExcelCsv: true,
    }
  };

  public assemblageLocationsEquipmentWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageLocationsEquipmentWrapper',
    title: 'Item Locations',
    showRefresh: false,
    dataFields: [
      {name: 'assemblageItemStorageDisplay.incompleteFlag', label: 'Incomplete', filterable: false, sortable: false, exportable: true},
      {name: 'locationRef.hierarchy', label: 'Location', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.onHandQty', label: 'On Hand', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.stratificationRef.name', label: 'Stratification', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.maintenanceActivity', label: 'Maintenance Activity', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.equipmentControlNumber', label: 'Equipment Control Number', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.manufacturerName', label: 'Manufacturer Name', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.modelNumber', label: 'Model Number', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.serialNumber', label: 'Serial Number', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageItemStorageDisplay.acquisitionDate', label: 'Acquisition Date', filterable: true, sortable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {header: 'Incomplete Flag', fieldName: 'assemblageItemStorageDisplay.incompleteFlag'},
        {header: 'Location', fieldName: 'locationRef.hierarchy'},
        {header: 'On Hand', fieldName: 'assemblageItemStorageDisplay.onHandQty'},
        {header: 'Stratification', fieldName: 'assemblageItemStorageDisplay.stratificationRef.name'},
        {header: 'Maintenance Activity', fieldName: 'assemblageItemStorageDisplay.maintenanceActivity'},
        {header: 'Equipment Control Number', fieldName: 'assemblageItemStorageDisplay.equipmentControlNumber'},
        {header: 'Manufacturer Name', fieldName: 'assemblageItemStorageDisplay.manufacturerName'},
        {header: 'Model Number', fieldName: 'assemblageItemStorageDisplay.modelNumber'},
        {header: 'Serial Number', fieldName: 'assemblageItemStorageDisplay.serialNumber'},
        {header: 'Acquisition Date', fieldName: 'assemblageItemStorageDisplay.acquisitionDate'}
      ],
      generateHeaders: true,
      fileName: 'assemblageLocations',
      exportAsExcelCsv: true,
    }
  };

  private newAssemblageLocationHeaderButton: LcHeaderButton = {
    actionId: 'newAssemblageLocationRecord',
    text: 'New',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Click here to create a new Assemblage Item Location Record',
      placement: 'top',
      ariaLabel: 'Click here to create a new Assemblage Item Location Record'
    },
    isDisabled: this.assemblageService.isEditingDisabled
  };

  @ViewChild('assemblageSearchWrapper')
  public assemblageSearchWrapperComponent: LcDataWrapperComponent;
  public assemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageSearchWrapper',
    title: 'Destination Assemblage',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {name: 'assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'displayAssociatedOrganization', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'buildControlNumber', label: 'Build Control Number', filterable: true, sortable: true, exportable: true},
      {name: 'stockNumber', label: 'Stock Number', filterable: true, sortable: true, exportable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'customerNodeRef.name', label: 'Customer', filterable: true, sortable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblage'
        },
        {
          header: 'Associated Organization',
          fieldName: 'displayAssociatedOrganization'
        },
        {
          header: 'Build Control Number',
          fieldName: 'buildControlNumber'
        },
        {
          header: 'Stock Number',
          fieldName: 'stockNumber'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'Customer',
          fieldName: 'customerNodeRef.name'
        }
      ],
      generateHeaders: true,
      fileName: 'assemblages',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  @ViewChild('transferRelationshipMessageBox', {static: true})
  public transferRelationshipMessageBox: LcMessageBoxComponent;
  public transferRelationshipMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('incompleteFlagWarningMessageBox', {static: true})
  public incompleteFlagWarningMessageBox: LcMessageBoxComponent;
  public incompleteFlagWarningMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
  };

  @ViewChild('yesNoMessageBox', { static: true })
  public yesNoMessageBox: LcMessageBoxComponent;
  public yesNoMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  public assemblageSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;


  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public assemblageService: AssemblageService,
              public assemblageApiService: AssemblageApiService,
              private assemblageLookupApiService: AssemblageLookupApiService,
              public notificationService: NotificationService,
              public locationApiService: LocationApiService,
              public loginService: LoginService,
              public inventoryService: InventoryService,
              public inventoryApiService: InventoryApiService,
              public utilService: UtilService,
              public searchUtilityService: SearchUtilityService,
              public accountabilityApiService: AccountabilityApiService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.getStratificationOptions();
    this.today = new Date();
  }

  public ngOnChanges(changes: SimpleChanges) {
    this.determineEquipment();
    this.addHeaderButton(this.newAssemblageLocationHeaderButton);
    this.newAdd = false;
    this.getLocationsByItemId();
    this.index = -1;
    this.assemblageService.allAssemblageLocationSearchSummaries = [];
  }

  public assemblageLocationSearchAllDataUpdated(data: any): void {
    this.assemblageService.allAssemblageLocationSearchSummaries = data.length ? data : [];
  }

  public assemblageLocationSearchDataDisplayUpdated(data: any): void {
    this.assemblageService.displayAssemblageLocationSearchSummaries = data.length ? data : [];
  }

  public trackActiveSectionSummary(index: number, assemblageLocation: InvItemLocation) {
    return assemblageLocation.itemLocationIdentifier;
  }

  public trackActiveAssemblageSectionSummary(index: number, assemblage: Assemblage) {
    return assemblage.id;
  }

  public determineEquipment() {
    if (this.assemblageItem.commodityCodeRef && !this.utilService.isNullOrUndefined(this.assemblageItem.commodityCodeRef.commodityType)) {
      this.isEquipment = this.assemblageItem.commodityCodeRef.commodityType.includes('Equipment');
    }
  }

  public getLocationsByItemId(): void {
    this.areResultsLoading = true;
    this.inventoryApiService.getInventoryRecordByAssemblageAndItem(this.assemblageItem.assemblageRef.id, this.assemblageItem.itemRef.id)
      .pipe(finalize(() => {
          this.areResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((newInventoryRecord: InvRecord) => {
        if (newInventoryRecord != null) {
          this.invRecord = newInventoryRecord;
        } else {
          this.createNewInventoryRecord();
        }
        for (let i = 0; i < this.invRecord.itemLocations.length; i++) {
          this.replaceNullFieldsForSingleLocationRecord(this.invRecord.itemLocations[i]);

          this.invRecord.itemLocations[i].assemblageItemStorageDisplay = this.invRecord.itemLocations[i].itemStorage[0];
          this.assemblageService.allAssemblageLocationSearchSummaries[i] = this.invRecord.itemLocations[i];
        }
        this.assemblageLocationsWrapperComponent.populateDataList(this.assemblageService.allAssemblageLocationSearchSummaries, true);
        this.calculateTotalOnHandQuantity();
      });
  }

  private replaceNullFieldsForAllLocationRecords() {
    for (let i = 0; i < this.invRecord.itemLocations.length; i++) {
      this.replaceNullFieldsForSingleLocationRecord(this.invRecord.itemLocations[i]);
    }
  }

  private replaceNullFieldsForSingleLocationRecord(itemLocation: InvItemLocation) {
    if (this.utilService.isNullOrUndefined(itemLocation.itemStorage[0].stratificationRef)) {
      itemLocation.itemStorage[0].stratificationRef = new InvStratificationRef();
    }

    itemLocation.inventoryAccountabilityRecord = new InvAccountabilityRecord();
    itemLocation.inventoryDestructionMethod = null;
  }

  private createNewInventoryRecord(): void {
    this.invRecord = new InvRecord();
    this.invRecord.catalogRef = this.assemblageItem.catalogRef;
    this.invRecord.itemLocations = new Array<InvItemLocation>();
    this.invRecord.itemRef = this.assemblageItem.itemRef;
    this.invRecord.assemblageRef = this.assemblageItem.assemblageRef;
    this.invRecord.assemblageItemRef = this.assemblageItem.getRef();
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.assemblageService.isEditingDisabled = false;
    if (this.isEquipment) {
      const headerButtons = this.assemblageLocationsEquipmentWrapperSettings.headerButtons;
      if (headerButtons.length < 1) {
        headerButtons.push(lcHeaderButton);
      }
    } else {
      const headerButtons = this.assemblageLocationsWrapperSettings.headerButtons;
      if (headerButtons.length < 1) {
        headerButtons.push(lcHeaderButton);
      }
    }
  }

  private removeHeaderButton(): void {
    this.assemblageService.isEditingDisabled = true;
    if (this.isEquipment) {
      const headerButtons = this.assemblageLocationsEquipmentWrapperSettings.headerButtons;
      if (headerButtons.length > 0) {
        this.assemblageLocationsEquipmentWrapperSettings.headerButtons.pop();
      }
    } else {
      const headerButtons = this.assemblageLocationsWrapperSettings.headerButtons;
      if (headerButtons.length > 0) {
        this.assemblageLocationsWrapperSettings.headerButtons.pop();
      }
    }
  }

  public deleteLocation(assemblageLocation: InvItemLocation) {
    this.loss = true;
    this.lossDelete = true;
    this.clearGainLossFields(assemblageLocation);
    this.getLossTypeOptions();
    this.index = this.assemblageService.allAssemblageLocationSearchSummaries.findIndex(location => location.itemLocationIdentifier === assemblageLocation.itemLocationIdentifier);
    this.originalLocation = this.utilService.deepCopy(assemblageLocation);
    this.quantityDifference = this.originalLocation.itemStorage[0].onHandQty;
    if (!this.utilService.isNullOrEmpty(assemblageLocation.itemStorage[0].stratificationRef.name)) {
      assemblageLocation.itemStorage[0].stratificationRef = this.mapStratificationRefDisplayText(assemblageLocation.itemStorage[0].stratificationRef);
    }
    // @ts-ignore
    assemblageLocation.locationRef = this.mapInventoryStorageLocationRefDisplayText(assemblageLocation.locationRef);
  }

  public saveDeleteLocationClicked(assemblageLocation: InvItemLocation) {
    this.locationToDelete = assemblageLocation;
    if (this.assemblageService.allAssemblageLocationSearchSummaries.length === 1 &&
      this.assemblageItem.minimumQuantityAllowance === 0 &&
      this.assemblageItem.dueInQuantity === 0) {
      this.confirmMessage = 'Since this is the last item location, and On Hand Quantity will be set to 0, this item will be deleted if you proceed because Allow Quantity and Due In Quantity are also set to 0. Do you wish to continue?';
      this.yesNoMessageBox.showDialog();
    } else {
      this.deleteLocation(assemblageLocation);
    }
  }

  public deleteAssemblageItem() {
    let currentAssemblage;
    this.assemblageService.getAssemblageById(this.assemblageItem.assemblageRef.id)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(assemblage => {
      currentAssemblage = new Assemblage(assemblage);
      this.assemblageApiService.deleteAssemblageItem(this.assemblageItem)
        .pipe(takeUntil(this.destroy$))
        .subscribe(response => {
          this.notificationService.successMsg('Assemblage Item ' + this.assemblageItem.itemRef.enterpriseProductIdentifier +
            ' has been deleted.');
          this.assemblageService.allAssemblageItemSearchSummaries.forEach(item => {
            if (item.id === this.assemblageItem.id) {
              this.assemblageService.allAssemblageItemSearchSummaries.pop();
            }
          });
          this.assemblageService.refreshAssemblageManagement$.next(true);
          this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
            'assemblage': currentAssemblage,
            'newAssemblage': false
          }, true);
          this.assemblageService.isEditingDisabled = false;
          this.yesNoAction = '';
          this.locationToDelete = new InvItemLocation();
        });
    });
  }

  public yesNoMessageBoxButtonClicked(action: string): void {
    this.yesNoAction = action;
    this.deleteLocation(this.locationToDelete);
  }


  public saveDeleteLocation(assemblageLocation: InvItemLocation) {
    if (this.validateItemLoss(assemblageLocation)) {
      this.assemblageService.allAssemblageLocationSearchSummaries.splice(this.index, 1);
      this.invRecord.itemLocations = this.assemblageService.allAssemblageLocationSearchSummaries;
      this.calculateTotalOnHandQuantity();
      if (this.invRecord.itemLocations.length > 0) {
        this.inventoryApiService.saveInventoryRecordForAssemblage(this.invRecord)
          .pipe(takeUntil(this.destroy$))
          .subscribe((newInventoryRecord: InvRecord) => {
            this.assemblageLocationsWrapperComponent.populateDataList(this.assemblageService.allAssemblageLocationSearchSummaries, true);
            this.notificationService.successMsg(`The Assemblage Item Location has been updated.`);
          });
      } else {
        this.inventoryApiService.deleteInventoryRecordForAssemblage(this.invRecord)
          .pipe(takeUntil(this.destroy$))
          .subscribe(result => {
            this.createNewInventoryRecord();
            this.assemblageLocationsWrapperComponent.populateDataList(this.assemblageService.allAssemblageLocationSearchSummaries, true);
            this.notificationService.successMsg(`The Assemblage Item Location has been deleted.`);
            if (this.yesNoAction === 'Yes') {
             this.deleteAssemblageItem();
            }
          });
      }
      this.setItemGainLossData(assemblageLocation);
      this.accountabilityApiService.saveAccountabilityLog(assemblageLocation.inventoryAccountabilityLog)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
        });
      this.saveBusinessEventHistory(this.invRecord.assemblageRef.id, this.invRecord, BusinessEventTypeAssemblageEnum.INVENTORY_LOSS,
        assemblageLocation.inventoryAccountabilityLog.quantity, assemblageLocation.inventoryAccountabilityLog.reasonCode,
        assemblageLocation.inventoryAccountabilityLog.description, assemblageLocation.inventoryAccountabilityLog.stratificationRef.name,
        assemblageLocation.inventoryAccountabilityLog.accountabilityCode)

      this.lossDelete = false;
      this.loss = false;
      this.index = -1;
    }
  }

  public editLocation(assemblageLocation: InvItemLocation) {
    this.removeHeaderButton();
    this.gain = false;
    this.loss = false;
    if (assemblageLocation.itemStorage[0].incompleteFlag) {
      this.incomplete = true;
    } else {
      this.incomplete = false;
    }
    this.index = this.assemblageService.allAssemblageLocationSearchSummaries.findIndex(location => location.itemLocationIdentifier === assemblageLocation.itemLocationIdentifier);
    this.originalLocation = this.utilService.deepCopy(assemblageLocation);
    this.origOnHand = this.originalLocation.itemStorage[0].onHandQty;
    this.getLocationOptions(this.assemblageItem.assemblageRef.customerNodeRef.id);
    this.setExpirationDateRequired();
    if (!this.utilService.isNullOrEmpty(assemblageLocation.itemStorage[0].stratificationRef.name)) {
      assemblageLocation.itemStorage[0].stratificationRef = this.mapStratificationRefDisplayText(assemblageLocation.itemStorage[0].stratificationRef);
    }
    // @ts-ignore
    assemblageLocation.locationRef = this.mapInventoryStorageLocationRefDisplayText(assemblageLocation.locationRef);
  }

  public determineGainOrLoss(assemblageLocation: InvItemLocation) {
    const newOnHand = assemblageLocation.itemStorage[0].onHandQty;
    if (this.origOnHand < newOnHand) {
      this.gain = true;
      this.loss = false;
      this.getGainTypeOptions();
      this.quantityDifference = newOnHand - this.origOnHand;
    } else if (this.origOnHand > newOnHand) {
      this.loss = true;
      this.gain = false;
      this.getLossTypeOptions();
      this.quantityDifference = this.origOnHand - newOnHand;
    } else {
      this.gain = false;
      this.loss = false;
      this.quantityDifference = 0;
    }
    this.clearGainLossFields(assemblageLocation);
  }

  public transferLocation() {
    this.isTransfer = true;
    this.removeHeaderButton();
  }

  public destroyLocation() {
    this.replaceNullFieldsForAllLocationRecords();
    this.isDestruction = true;
    this.removeHeaderButton();
    this.getDestructionMethodOptions();
  }

  public cancelTransferLocation() {
    this.addHeaderButton(this.newAssemblageLocationHeaderButton);
    this.isTransfer = false;
    this.searchInput = '';
    this.inventoryStorageLocationRef = [];
    this.clearTransferFields();
  }

  private clearTransferFields() {
    this.assemblageService.allAssemblageLocationSearchSummaries.forEach(location => {
      location.destinationLocationRef = null;
      location.transferQuantity = 0;
    });
    this.invRecord.itemLocations.forEach(itemLocation => {
      itemLocation.itemStorage[0].transferQuantity = 0;
    });
  }

  public saveTransferLocation() {
    if (this.assemblageItem.primeSubType === 'Prime' || this.assemblageItem.primeSubType === 'Substitute') {
      this.transferRelationshipMessageBox.showDialog();
    } else {
      this.processTransferLocation();
    }
  }

  public confirmTransfer(value) {
    if (value === 'Yes') {
      this.processTransferLocation();
    }
  }

  public processTransferLocation() {
    const sourceInventoryRecord = this.utilService.deepCopy(this.invRecord);
    const destinationInventoryRecord = this.utilService.deepCopy(this.invRecord);
    const accountabilityRecordLogs = [];
    let lossType: InvLossType = new InvLossType();
    let gainType: InvGainType = new InvGainType();

    sourceInventoryRecord.itemLocations.forEach(sourceItemLocation => {
      if (sourceItemLocation.itemStorage[0].transferQuantity > 0) {
        sourceItemLocation.itemStorage[0].onHandQty = sourceItemLocation.itemStorage[0].onHandQty - sourceItemLocation.itemStorage[0].transferQuantity;
        lossType.code = BusinessEventTypeAssemblageEnum.INVENTORY_TRANSFER_LOSS;
        sourceItemLocation.inventoryLossType = lossType;
        this.setItemGainLossData(sourceItemLocation);
        accountabilityRecordLogs.push(sourceItemLocation.inventoryAccountabilityLog);
      }
    });

    sourceInventoryRecord.itemLocations = sourceInventoryRecord.itemLocations.filter(record => record.itemStorage[0].onHandQty > 0);
    destinationInventoryRecord.itemLocations = this.assemblageService.allAssemblageLocationSearchSummaries.filter(record => record.itemStorage[0].transferQuantity > 0);

    if (this.isValidTransfer(destinationInventoryRecord)) {
      this.inventoryApiService.saveInventoryRecordForAssemblage(sourceInventoryRecord)
        .pipe(takeUntil(this.destroy$))
        .subscribe((newInventoryRecord: InvRecord) => {
          this.invRecord = newInventoryRecord;
          for (let i = 0; i < this.invRecord.itemLocations.length; i++) {
            this.invRecord.itemLocations[i].assemblageItemStorageDisplay = this.invRecord.itemLocations[i].itemStorage[0];
          }
          this.assemblageService.allAssemblageLocationSearchSummaries = this.invRecord.itemLocations;
          this.assemblageLocationsWrapperComponent.populateDataList(this.assemblageService.allAssemblageLocationSearchSummaries);
          this.saveBusinessEventHistory(sourceInventoryRecord.assemblageRef.id, sourceInventoryRecord, BusinessEventTypeAssemblageEnum.INVENTORY_TRANSFER_LOSS);

          destinationInventoryRecord.assemblageRef.id = this.selectedDestinationAssemblage.id;
          destinationInventoryRecord.itemLocations.forEach(destinationItemLocation => {
            destinationItemLocation.itemStorage[0].onHandQty = destinationItemLocation.itemStorage[0].transferQuantity;
            destinationItemLocation.locationRef = destinationItemLocation.destinationLocationRef;
            gainType.code = BusinessEventTypeAssemblageEnum.INVENTORY_TRANSFER_GAIN;
            destinationItemLocation.inventoryGainType = gainType;
            this.setItemGainLossData(destinationItemLocation);
            accountabilityRecordLogs.push(destinationItemLocation.inventoryAccountabilityLog);
          });
          this.inventoryApiService.transferInventoryRecordForAssemblage(destinationInventoryRecord)
            .pipe(takeUntil(this.destroy$))
            .subscribe((newInventoryRecord: InvRecord) => {
              this.saveBusinessEventHistory(this.selectedDestinationAssemblage.id, destinationInventoryRecord, BusinessEventTypeAssemblageEnum.INVENTORY_TRANSFER_GAIN);
              this.accountabilityApiService.saveAccountabilityLogs(accountabilityRecordLogs)
                .pipe(takeUntil(this.destroy$))
                .subscribe(() => {
                  this.notificationService.successMsg(`The Assemblage Item quantities have been transferred.`);
                  this.calculateTotalOnHandQuantity();
                  this.addHeaderButton(this.newAssemblageLocationHeaderButton);
                  this.isTransfer = false;
                });
              if (this.assemblageItem.primeSubType === 'Substitute' && this.utilService.isArrayNullOrEmpty(this.invRecord.itemLocations)) {
                this.assemblageItem.primeItemRef = null;
                this.assemblageItem.primeRatio = 0;
                this.assemblageItem.primeSubType = '';

                this.assemblageApiService.savePrimeSubItems(new Array(this.assemblageItem))
                  .pipe(takeUntil(this.destroy$))
                  .subscribe(response => {
                      this.notificationService.successMsg('This item was removed as a Substitute Item now that the on hand quantity is 0.');
                    }
                  );
              }
            });
        });
    }
  }

  public saveDestructionLocation() {
    const remainingRecord = this.utilService.deepCopy(this.invRecord);
    const destructionRecord = this.utilService.deepCopy(this.invRecord);
    const accountabilityRecordLogs = [];

    remainingRecord.itemLocations.forEach(remainingLocation => {
      if (remainingLocation.inventoryAccountabilityRecord.quantity > 0) {
        remainingLocation.itemStorage[0].onHandQty = remainingLocation.itemStorage[0].onHandQty - remainingLocation.inventoryAccountabilityRecord.quantity;
      }
    });

    remainingRecord.itemLocations = remainingRecord.itemLocations.filter(record => record.itemStorage[0].onHandQty > 0);

    destructionRecord.itemLocations = destructionRecord.itemLocations.filter(record => record.inventoryAccountabilityRecord.quantity > 0);

    destructionRecord.itemLocations.forEach(destructionItemLocation => {
      this.setItemGainLossData(destructionItemLocation);
      accountabilityRecordLogs.push(destructionItemLocation.inventoryAccountabilityLog);
    });

    if (this.isValidDestruction(destructionRecord)) {
      this.inventoryApiService.saveInventoryRecordForAssemblage(remainingRecord)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.invRecord = remainingRecord;
          for (let i = 0; i < this.invRecord.itemLocations.length; i++) {
            this.invRecord.itemLocations[i].assemblageItemStorageDisplay = this.invRecord.itemLocations[i].itemStorage[0];
          }
          this.assemblageService.allAssemblageLocationSearchSummaries = this.invRecord.itemLocations;
          this.assemblageLocationsWrapperComponent.populateDataList(this.assemblageService.allAssemblageLocationSearchSummaries);
          this.calculateTotalOnHandQuantity();

          this.saveBusinessEventHistory(destructionRecord.assemblageRef.id, destructionRecord, BusinessEventTypeAssemblageEnum.DESTRUCTION_LOSS);

          this.accountabilityApiService.saveAccountabilityLogs(accountabilityRecordLogs)
            .pipe(takeUntil(this.destroy$))
            .subscribe(() => {
              this.notificationService.successMsg(`The Assemblage Item Location quantities have been destroyed.`);
              this.addHeaderButton(this.newAssemblageLocationHeaderButton);
              this.isDestruction = false;
            });
        });
    }
  }

  public cancelDestructionLocation() {
    this.addHeaderButton(this.newAssemblageLocationHeaderButton);
    this.isDestruction = false;
  }


  public getStratificationOptions() {
    this.loadingStratificationRefs = true;
    this.assemblageLookupApiService.getStratificationRefs()
      .pipe(tap(() => this.loadingStratificationRefs = false),
        takeUntil(this.destroy$))
      .subscribe(refs => {
        this.stratificationRef = this.utilService.sortByName(refs, 'name')
          .map(ref => this.mapStratificationRefDisplayText(ref));
      });
  }

  private mapStratificationRefDisplayText(ref: InvStratificationRef) {
    return {
      ...ref,
      displayText: `${ref.name}`
    };
  }

  public getLocationOptions(id: string) {
    this.loadingStorageAreaLocations = true;
    this.locationApiService.getStorageLocationRefsByOrgId(id)
      .pipe(tap(() => this.loadingStorageAreaLocations = false),
        takeUntil(this.destroy$))
      .subscribe(refs => {
        this.inventoryStorageLocationRef = this.utilService.sortByName(refs, 'hierarchy')
          .map(ref => this.mapInventoryStorageLocationRefDisplayText(ref));
      });
  }

  private mapInventoryStorageLocationRefDisplayText(ref: InventoryStorageLocationRef) {
    return {
      ...ref,
      displayText: `${ref.hierarchy}`
    };
  }

  public getGainTypeOptions() {
    this.loadingGainTypes = true;
    this.accountabilityApiService.getGainTypes()
      .pipe(tap(() => this.loadingGainTypes = false),
        takeUntil(this.destroy$))
      .subscribe(refs => {
        this.gainCode = this.utilService.sortByName(refs, 'description')
          .map(ref => this.mapGainTypeCodeDisplayText(ref));
      });
  }

  private mapGainTypeCodeDisplayText(ref: InvGainType) {
    return {
      ...ref,
      displayText: `${ref.description}`
    };
  }

  public getLossTypeOptions() {
    this.loadingLossTypes = true;
    this.accountabilityApiService.getLossTypes()
      .pipe(tap(() => this.loadingLossTypes = false),
        takeUntil(this.destroy$))
      .subscribe(refs => {
        this.lossCode = this.utilService.sortByName(refs, 'description')
          .map(ref => this.mapLossTypeCodeDisplayText(ref));
      });
  }

  private mapLossTypeCodeDisplayText(ref: InvGainType) {
    return {
      ...ref,
      displayText: `${ref.description}`
    };
  }

  public getDestructionMethodOptions() {
    this.loadingDestructionMethods = true;
    this.accountabilityApiService.getDestructionMethods().pipe(
      tap(() => {
        this.loadingDestructionMethods = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InvDestructionMethod[]) => {
      this.destructionMethods = this.utilService.sortByName(result, 'name')
        .map(ref => this.mapDestructionMethodDisplayText(ref));
    });
  }

  private mapDestructionMethodDisplayText(ref: InvDestructionMethod) {
    return {
      ...ref,
      displayText: `${ref.name}`
    };
  }


  public saveClicked(assemblageLocation: InvItemLocation) {
    if (this.isValid(assemblageLocation)) {
      this.incomplete = true;
      this.addHeaderButton(this.newAssemblageLocationHeaderButton);
      this.incompleteFlagWarningMessages = [];
      if (this.newAdd) {
        this.newAdd = false;
        if (this.utilService.isNullOrEmpty(this.invRecord.inventorySystemRef.id)) {
          this.invRecord.inventorySystemRef = this.inventoryStorageLocationRef[0].systemRef;
        }
        if (!this.utilService.isNullOrUndefined(this.split)) {
          this.updateSplitLocationOnHandQty(assemblageLocation);
        }
        this.quantityDifference = assemblageLocation.itemStorage[0].onHandQty;
      }
      if (assemblageLocation.itemStorage[0].onHandQty === 0) {
        this.saveDeleteLocation(assemblageLocation);
      } else {
        if (this.gain || this.loss) {
          this.setItemGainLossData(assemblageLocation);
        }

        this.replaceNullFieldsForSingleLocationRecord(assemblageLocation);
        if (this.utilService.isNullOrUndefined(assemblageLocation.itemStorage[0].stratificationRef)) {
          assemblageLocation.itemStorage[0].stratificationRef = new InvStratificationRef();
        }
        if (!assemblageLocation.itemStorage[0].incompleteFlag
          && !this.assemblageService.allowComplete(assemblageLocation, this.incompleteFlagWarningMessages, this.isEquipment, false, this.assemblageItem.expirationType)) {
          assemblageLocation.itemStorage[0].incompleteFlag = true;
        }
        this.invRecord.itemLocations = this.assemblageService.allAssemblageLocationSearchSummaries;
        this.inventoryApiService.saveInventoryRecordForAssemblage(this.invRecord)
          .pipe(takeUntil(this.destroy$))
          .subscribe((newInventoryRecord: InvRecord) => {
            this.invRecord = newInventoryRecord;
            for (let i = 0; i < this.invRecord.itemLocations.length; i++) {
              this.invRecord.itemLocations[i].assemblageItemStorageDisplay = this.invRecord.itemLocations[i].itemStorage[0];
            }
            this.assemblageService.allAssemblageLocationSearchSummaries = this.invRecord.itemLocations;
            this.assemblageLocationsWrapperComponent.populateDataList(this.assemblageService.allAssemblageLocationSearchSummaries, true);
            if (this.gain || this.loss) {
              this.gain = false;
              this.loss = false;
              this.accountabilityApiService.saveAccountabilityLog(assemblageLocation.inventoryAccountabilityLog)
                .pipe(takeUntil(this.destroy$))
                .subscribe(() => {
                });
              let eventType = BusinessEventTypeAssemblageEnum.INVENTORY_GAIN;
              if (assemblageLocation.inventoryAccountabilityLog.accountabilityType === 'Inventory Loss') {
                eventType = BusinessEventTypeAssemblageEnum.INVENTORY_LOSS;
              }
              this.saveBusinessEventHistory(this.invRecord.assemblageRef.id, this.invRecord, eventType, assemblageLocation.inventoryAccountabilityLog.quantity,
                assemblageLocation.inventoryAccountabilityLog.reasonCode, assemblageLocation.inventoryAccountabilityLog.description,
                assemblageLocation.inventoryAccountabilityLog.stratificationRef.name, assemblageLocation.inventoryAccountabilityLog.accountabilityCode);
            }
            this.notificationService.successMsg(`The Assemblage Item Location has been updated.`);
          });
        this.calculateTotalOnHandQuantity();
      }
      this.index = -1;
      this.split = null;
      this.expirationDateRequired = false;

      if (!this.utilService.isArrayNullOrEmpty(this.incompleteFlagWarningMessages)) {
        this.incompleteFlagWarningMessageBox.showDialog();
      }
    }
  }

  private updateSplitLocationOnHandQty(assemblageLocation: InvItemLocation) {
    this.assemblageService.allAssemblageLocationSearchSummaries[this.assemblageService.allAssemblageLocationSearchSummaries
      .findIndex(location => location.itemLocationIdentifier === this.split.itemLocationIdentifier)].itemStorage[0].onHandQty =
      this.split.itemStorage[0].onHandQty - assemblageLocation.itemStorage[0].onHandQty;
  }

  public calculateTotalOnHandQuantity() {
    let onHandTotal = 0;
    for (let i = 0; i < this.invRecord.itemLocations.length; i++) {
      onHandTotal += this.invRecord.itemLocations[i].itemStorage[0].onHandQty;
    }
    Promise.resolve(null).then(() => this.assemblageItem.onHandQuantity = onHandTotal);
  }

  public cancelClicked(assemblageLocation: InvItemLocation) {
    this.addHeaderButton(this.newAssemblageLocationHeaderButton);
    this.index = -1;
    this.gain = false;
    this.loss = false;
    this.lossDelete = false;
    this.split = null;
    this.inventoryStorageLocationRef = [];
    this.incomplete = true;
    this.expirationDateRequired = false;
    if (this.newAdd) {
      this.newAdd = false;
      this.assemblageService.allAssemblageLocationSearchSummaries.shift();
    } else {
      this.assemblageService.allAssemblageLocationSearchSummaries[this.assemblageService.allAssemblageLocationSearchSummaries
        .findIndex(location => location.itemLocationIdentifier === assemblageLocation.itemLocationIdentifier)] = this.originalLocation;
      this.assemblageLocationsWrapperComponent.populateDataList(this.assemblageService.allAssemblageLocationSearchSummaries, true);
    }
  }

  public onHeaderButtonClicked(actionId: string): void {
    this.getLocationOptions(this.assemblageItem.assemblageRef.customerNodeRef.id);
    this.newAdd = true;
    this.index = 0;
    this.removeHeaderButton();
    const newLocation: InvItemLocation = new InvItemLocation();
    newLocation.itemStorage[0] = new InvItemStorage();
    newLocation.itemStorage[0].onHandQty = 1;
    this.setExpirationDateRequired();
    if (actionId === 'newAssemblageLocationRecord') {
      newLocation.locationRef = new InventoryStorageLocationRef();
      newLocation.itemStorage[0].stratificationRef = new InvStratificationRef();
      newLocation.itemStorage[0].incompleteFlag = true;
      this.gain = true;
      this.getGainTypeOptions();
    } else if (actionId === 'splitAssemblageLocationRecord') {
      newLocation.locationRef = this.split.locationRef;
      newLocation.itemStorage[0].incompleteFlag = this.split.itemStorage[0].incompleteFlag;
      newLocation.itemStorage[0].onHandQty = this.split.itemStorage[0].onHandQty;
      newLocation.itemStorage[0].stratificationRef = this.split.itemStorage[0].stratificationRef;
      newLocation.itemStorage[0].lotNumber = this.split.itemStorage[0].lotNumber;
      newLocation.itemStorage[0].manufacturerName = this.split.itemStorage[0].manufacturerName;
      newLocation.itemStorage[0].manufacturerDate = this.split.itemStorage[0].manufacturerDate;
      newLocation.itemStorage[0].expirationDate = this.split.itemStorage[0].expirationDate;
      newLocation.itemStorage[0].revisedExpirationDate = this.split.itemStorage[0].revisedExpirationDate;
      newLocation.itemStorage[0].authorityForExtension = this.split.itemStorage[0].authorityForExtension;
      newLocation.itemStorage[0].emergencyUseAuthorization = this.split.itemStorage[0].emergencyUseAuthorization;
      if (!this.utilService.isNullOrEmpty(newLocation.itemStorage[0].stratificationRef.name)) {
        newLocation.itemStorage[0].stratificationRef = this.mapStratificationRefDisplayText(newLocation.itemStorage[0].stratificationRef);
      }
      // @ts-ignore
      newLocation.locationRef = this.mapInventoryStorageLocationRefDisplayText(newLocation.locationRef);
    }
    this.assemblageService.allAssemblageLocationSearchSummaries.unshift(newLocation);
    this.assemblageLocationsWrapperComponent.populateDataList(this.assemblageService.allAssemblageLocationSearchSummaries, true);
  }

  private isValid(assemblageLocation: InvItemLocation) {
    let valid = true;
    if (this.utilService.isNullOrUndefined(assemblageLocation.locationRef)
      || this.utilService.isNullOrUndefined(assemblageLocation.locationRef.id)) {
      this.notificationService.errorMsg('Location is required.');
      valid = false;
    }
    if (assemblageLocation.itemStorage[0].onHandQty < this.minQuantityValue) {
      this.notificationService.errorMsg('The On Hand Quantity must be greater than or equal to 1.');
      valid = false;
    }
    if (!this.utilService.isNullOrUndefined(this.split)) {
      if (assemblageLocation.itemStorage[0].onHandQty >= this.split.itemStorage[0].onHandQty) {
        this.notificationService.errorMsg('The On Hand Quantity must be less than the splitting location On Hand Quantity of ' + this.split.itemStorage[0].onHandQty + '.');
        valid = false;
      }
    }
    if (!this.utilService.isNullOrUndefined(assemblageLocation.itemStorage[0].manufacturerDate)) {
      if (this.utilService.isFutureDate(assemblageLocation.itemStorage[0].manufacturerDate)) {
        this.notificationService.errorMsg('Manufacturer Date cannot be a future date.');
        valid = false;
      }
    }
    if (valid) {
      if (this.gain) {
        valid = this.validateItemGain(assemblageLocation);
      } else if (this.loss) {
        valid = this.validateItemLoss(assemblageLocation);
      }
    }
    return valid;
  }

  public splitLocation(assemblageLocation: InvItemLocation) {
    if (assemblageLocation.itemStorage[0].incompleteFlag) {
      this.incomplete = true;
    } else {
      this.incomplete = false;
    }
    this.removeHeaderButton();
    this.split = this.utilService.deepCopy(assemblageLocation);
    this.onHeaderButtonClicked('splitAssemblageLocationRecord');
  }

  public mergeLocation() {
    if (this.assemblageService.allAssemblageLocationSearchSummaries.filter(location => location.selected).length > 1) {
      this.removeHeaderButton();
      this.setExpirationDateRequired();
      this.originalAllAssemblageLocationSearchSummaries = this.utilService.deepCopy(this.assemblageService.allAssemblageLocationSearchSummaries);
      this.getLocationOptions(this.assemblageItem.assemblageRef.customerNodeRef.id);
      this.assemblageService.allAssemblageLocationSearchSummaries.forEach(location => {
        if (location.selected) {
          if (!this.utilService.isNullOrEmpty(location.itemStorage[0].stratificationRef.name)) {
            location.itemStorage[0].stratificationRef = this.mapStratificationRefDisplayText(location.itemStorage[0].stratificationRef);
          }
          // @ts-ignore
          location.locationRef = this.mapInventoryStorageLocationRefDisplayText(location.locationRef);
        }
      });
      this.merge = true;
    } else {
      this.notificationService.errorMsg('At least 2 locations must be selected to merge.');
    }
  }

  public saveMergeLocations() {
    let originalSum: number = 0;
    let updatedSum: number = 0;
    this.originalAllAssemblageLocationSearchSummaries.filter(location => location.selected).forEach(l => originalSum += l.itemStorage[0].onHandQty);
    this.assemblageService.allAssemblageLocationSearchSummaries.filter(location => location.selected).forEach(l => updatedSum += l.itemStorage[0].onHandQty);
    this.incompleteFlagWarningMessages = [];
    if (originalSum === updatedSum) {
      let i = this.assemblageService.allAssemblageLocationSearchSummaries.length;
      while (i--) {
        if (this.assemblageService.allAssemblageLocationSearchSummaries[i].selected) {
          if (this.utilService.isNullOrEmpty(this.assemblageService.allAssemblageLocationSearchSummaries[i].itemStorage[0].onHandQty)
            || this.assemblageService.allAssemblageLocationSearchSummaries[i].itemStorage[0].onHandQty === 0) {
            this.assemblageService.allAssemblageLocationSearchSummaries.splice(i, 1);
          } else {
            this.assemblageService.allAssemblageLocationSearchSummaries[i].selected = false;
            if (this.utilService.isNullOrUndefined(this.assemblageService.allAssemblageLocationSearchSummaries[i].itemStorage[0].stratificationRef)) {
              this.assemblageService.allAssemblageLocationSearchSummaries[i].itemStorage[0].stratificationRef = new InvStratificationRef();
            }
            if (!this.assemblageService.allAssemblageLocationSearchSummaries[i].itemStorage[0].incompleteFlag
              && !this.assemblageService.allowComplete(this.assemblageService.allAssemblageLocationSearchSummaries[i], this.incompleteFlagWarningMessages, this.isEquipment, false, this.assemblageItem.expirationType)) {
              this.assemblageService.allAssemblageLocationSearchSummaries[i].itemStorage[0].incompleteFlag = true;
            }
          }
        }
      }
      this.invRecord.itemLocations = this.assemblageService.allAssemblageLocationSearchSummaries;
      this.inventoryApiService.saveInventoryRecordForAssemblage(this.invRecord)
        .pipe(takeUntil(this.destroy$))
        .subscribe((newInventoryRecord: InvRecord) => {
          this.invRecord = newInventoryRecord;
          for (let i = 0; i < this.invRecord.itemLocations.length; i++) {
            this.invRecord.itemLocations[i].assemblageItemStorageDisplay = this.invRecord.itemLocations[i].itemStorage[0];
          }
          this.assemblageService.allAssemblageLocationSearchSummaries = this.invRecord.itemLocations;
          this.assemblageLocationsWrapperComponent.populateDataList(this.assemblageService.allAssemblageLocationSearchSummaries, true);
          this.notificationService.successMsg(`The Assemblage Locations have been merged.`);
          this.addHeaderButton(this.newAssemblageLocationHeaderButton);
          this.merge = false;
          if (!this.utilService.isArrayNullOrEmpty(this.incompleteFlagWarningMessages)) {
            this.incompleteFlagWarningMessageBox.showDialog();
          }
        });
    } else {
      this.notificationService.errorMsg('The updated On Hand Quantity for the merged locations (' + updatedSum + ') must equal the original On Hand Quantity for the merged locations (' + originalSum + ').');
    }
  }

  public cancelMergeLocations() {
    this.addHeaderButton(this.newAssemblageLocationHeaderButton);
    this.assemblageService.allAssemblageLocationSearchSummaries = this.originalAllAssemblageLocationSearchSummaries;
    this.assemblageService.allAssemblageLocationSearchSummaries.forEach(location => location.selected = false);
    this.assemblageLocationsWrapperComponent.populateDataList(this.assemblageService.allAssemblageLocationSearchSummaries, true);
    this.merge = false;
  }

  public executeSearch(search?: string): void {
    this.searchButtonClicked = true;
    this.searchInput = search;
    this.searchButtonClicked = true;
    this.getAssemblageSearchResultsAndAggregations();
  }

  public assemblageSearchAllDataUpdated(data: any): void {
    this.assemblageService.allMassUpdateAssemblageSearchSummaries = data.length ? data : [];
  }

  public assemblageSearchDataDisplayUpdated(data: any): void {
    this.assemblageService.displayMassUpdateAssemblageSearchSummaries = data.length ? data : [];
  }

  public getAssemblageSearchResultsAndAggregations(): void {
    this.areResultsLoading = true;
    this.assemblageService.allMassUpdateAssemblageSearchSummaries = [];
    this.assemblageApiService.getAssemblageSearchResultsAndAggregations(
      this.searchInput,
      this.buildSearchCriteria(),
      false,
      '')
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.areResultsLoading = false;
        }))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  private processSearchResponse(response) {
    const assemblages = response.results;
    for (let i = 0; i < assemblages.length; i++) {
      assemblages[i].assemblage = assemblages[i].identifier.concat(' ').concat(assemblages[i].increment).concat(' ')
        .concat(assemblages[i].instance).concat(' ').concat(assemblages[i].subAssemblage);
      assemblages[i].displayAssociatedOrganization = assemblages[i].associatedOrganizationRef.code
        .concat(' - ').concat(assemblages[i].associatedOrganizationRef.name);
      this.assemblageService.allMassUpdateAssemblageSearchSummaries[i] = new Assemblage(assemblages[i]);
    }
    this.assemblageSearchWrapperComponent.populateDataList(this.assemblageService.allMassUpdateAssemblageSearchSummaries);

    this.areResultsLoading = false;
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];
    return searchCriteria;
  }

  public onDestinationAssemblageClick(assemblage: Assemblage) {
    this.selectedDestinationAssemblage = assemblage;

    this.getLocationOptions(this.selectedDestinationAssemblage.customerNodeRef.id);
  }

  private isValidTransfer(destinationInventoryRecord: InvRecord) {
    let valid = true;

    if (this.utilService.isNullOrUndefined(this.selectedDestinationAssemblage)) {
      this.notificationService.errorMsg('Destination Assemblage is mandatory when performing an item transfer.');
      valid = false;
    } else {
      if (this.assemblageItem.assemblageRef.customerNodeRef.name.indexOf('LOG') === -1
        && this.assemblageItem.assemblageRef.customerNodeRef.id !== this.selectedDestinationAssemblage.customerNodeRef.id) {
        this.notificationService.errorMsg('When the Source Assemblage is customer owned, the selected Destination Assemblage must belong to the same customer.');
        valid = false;
      }

      if (this.assemblageItem.assemblageRef.customerNodeRef.name.indexOf('LOG') > -1 && this.selectedDestinationAssemblage.customerNodeRef.name.indexOf('LOG') === -1) {
        this.notificationService.errorMsg('When the Source Assemblage is LOG owned, the selected Destination Assemblage must be LOG owned.');
        valid = false;
      }

      if (this.assemblageItem.assemblageRef.id === this.selectedDestinationAssemblage.id) {
        this.notificationService.errorMsg('The Destination Assemblage must be different from the Source Assemblage.');
        valid = false;
      }
    }

    if (this.utilService.isNullOrUndefined(destinationInventoryRecord.itemLocations) || destinationInventoryRecord.itemLocations.length === 0) {
      this.notificationService.errorMsg('At least one transfer quantity must be entered when performing an item transfer.');
      valid = false;
    }

    destinationInventoryRecord.itemLocations.forEach(location => {
      if (this.utilService.isNullOrUndefined(location.destinationLocationRef) || this.utilService.isStringNullOrEmpty(location.destinationLocationRef.id)) {
        this.notificationService.errorMsg('Destination Location is required when Transfer Quantity is greater than 0.');
        valid = false;
      }

      if (location.itemStorage[0].transferQuantity > location.itemStorage[0].onHandQty) {
        this.notificationService.errorMsg('Transfer Quantity may not be greater than the source location On Hand Quantity');
        valid = false;
      } else if (location.itemStorage[0].transferQuantity < this.minQuantityValue) {
          this.notificationService.errorMsg('Transfer Quantity may not be less than ' + this.minQuantityValue + '.');
          valid = false;
      }
    });

    return valid;
  }

  private isValidDestruction(destructionRecord: InvRecord) {
    let valid = true;

    if (this.utilService.isNullOrUndefined(destructionRecord.itemLocations) || destructionRecord.itemLocations.length === 0) {
      this.notificationService.errorMsg('At least one destruction quantity must be entered when performing an item destruction.');
      valid = false;
    }

    destructionRecord.itemLocations.forEach(location => {
      if (this.utilService.isNullOrUndefined(location.inventoryDestructionMethod) || this.utilService.isStringNullOrEmpty(location.inventoryDestructionMethod.id)) {
        this.notificationService.errorMsg('Destruction Method is required when Transfer Quantity is greater than 0.');
        valid = false;
      }

      if (location.itemStorage[0].onHandQty - location.inventoryAccountabilityRecord.quantity < 0) {
        this.notificationService.errorMsg('Quantity Destroyed may not bring the total On Hand Quantity below 0.');
        valid = false;
      }
    });

    return valid;
  }

  private clearGainLossFields(location: InvItemLocation) {
    location.inventoryAccountabilityRecord = new InvAccountabilityRecord();
    location.inventoryAccountabilityRecord.quantity = null;
    if (this.gain) {
      location.inventoryGainType = new InvGainType();
    } else if (this.loss) {
      location.inventoryLossType = new InvLossType();
    }
    if (!this.utilService.isNullOrEmpty(location.itemStorage[0].stratificationRef.name)) {
      location.inventoryAccountabilityRecord.transferToStratificationRef = this.mapStratificationRefDisplayText(location.itemStorage[0].stratificationRef);
    }
  }

  private setItemGainLossData(assemblageLocation: InvItemLocation) {
    assemblageLocation.inventoryAccountabilityLog = new InvAccountabilityLog();
    if (this.gain && !this.utilService.isNullOrUndefined(assemblageLocation.inventoryGainType)) {
      assemblageLocation.inventoryAccountabilityLog.description = assemblageLocation.inventoryGainType.description;
      assemblageLocation.inventoryAccountabilityLog.accountabilityType = 'Inventory Gain';
      assemblageLocation.inventoryAccountabilityLog.accountabilityCode = assemblageLocation.inventoryGainType.code;
      assemblageLocation.inventoryAccountabilityLog.reasonCode = assemblageLocation.inventoryGainType.reasonCode;
      assemblageLocation.inventoryAccountabilityLog.quantity = this.quantityDifference;
    }
    if (this.loss && !this.utilService.isNullOrUndefined(assemblageLocation.inventoryLossType)) {
      assemblageLocation.inventoryAccountabilityLog.description = assemblageLocation.inventoryLossType.description;
      assemblageLocation.inventoryAccountabilityLog.accountabilityType = 'Inventory Loss';
      assemblageLocation.inventoryAccountabilityLog.accountabilityCode = assemblageLocation.inventoryLossType.code;
      assemblageLocation.inventoryAccountabilityLog.reasonCode = assemblageLocation.inventoryLossType.reasonCode;
      assemblageLocation.inventoryAccountabilityLog.quantity = this.quantityDifference;
    }
    if (this.isDestruction && !this.utilService.isNullOrUndefined(assemblageLocation.inventoryDestructionMethod)) {
      assemblageLocation.inventoryAccountabilityLog.description = assemblageLocation.inventoryDestructionMethod.name;
      assemblageLocation.inventoryAccountabilityLog.accountabilityType = 'Destruction Loss';
      assemblageLocation.inventoryAccountabilityLog.quantity = assemblageLocation.inventoryAccountabilityRecord.quantity;
    }
    if (this.isTransfer ) {
      if (!this.utilService.isNullOrUndefined(assemblageLocation.inventoryGainType)) {
        assemblageLocation.inventoryAccountabilityLog.accountabilityType = 'Inventory Transfer Gain';
        assemblageLocation.inventoryAccountabilityLog.accountabilityCode = assemblageLocation.inventoryGainType.code;

      } else {
        assemblageLocation.inventoryAccountabilityLog.accountabilityType = 'Inventory Transfer Loss';
        assemblageLocation.inventoryAccountabilityLog.accountabilityCode = assemblageLocation.inventoryLossType.code;
      }
      assemblageLocation.inventoryAccountabilityLog.quantity = assemblageLocation.itemStorage[0].transferQuantity;
    }
    assemblageLocation.inventoryAccountabilityLog.stratificationRef = assemblageLocation.itemStorage[0].stratificationRef;
    assemblageLocation.inventoryAccountabilityLog.itemLocationId = assemblageLocation.locationRef.id;
    assemblageLocation.inventoryAccountabilityLog.commodityType = this.assemblageItem.commodityCodeRef.commodityType;
    assemblageLocation.inventoryAccountabilityLog.inventoryRecordRefId = this.invRecord.itemRef.id;
    assemblageLocation.inventoryAccountabilityLog.storageRecordId = assemblageLocation.itemStorage[0].itemStorageIdentifier;
    assemblageLocation.inventoryAccountabilityLog.manufacturerDate = assemblageLocation.itemStorage[0].manufacturerDate;
    assemblageLocation.inventoryAccountabilityLog.expirationDate = assemblageLocation.itemStorage[0].expirationDate;
    assemblageLocation.inventoryAccountabilityLog.lotNumber = assemblageLocation.itemStorage[0].lotNumber;
    // TODO: Find out where to get the unit of inventory data
    assemblageLocation.inventoryAccountabilityLog.unitOfInventory = this.invRecord.unitOfInventory.name;
    assemblageLocation.inventoryAccountabilityLog.unitOfInventoryPrice = this.invRecord.movingAverageCost;
    assemblageLocation.inventoryAccountabilityLog.unitOfInventoryQty = this.invRecord.unitOfInventory.packageBase.qty;
    if ( assemblageLocation.inventoryAccountabilityRecord && assemblageLocation.inventoryAccountabilityRecord !== null) {
      if (assemblageLocation.inventoryAccountabilityRecord.externalDocument !== null) {
        assemblageLocation.inventoryAccountabilityLog.externalDocnum = assemblageLocation.inventoryAccountabilityRecord.externalDocument;
      }
      if (assemblageLocation.inventoryAccountabilityRecord.comments !== null) {
        assemblageLocation.inventoryAccountabilityLog.comments = assemblageLocation.inventoryAccountabilityRecord.comments;
      }
    }

    // TODO: The transportation required indicator needs to be saved but there is not a place in the db to save it yet
  }

  private validateItemGain(itemLocation: InvItemLocation): boolean {
    let valid = true;
    if (this.utilService.isNullOrUndefined(itemLocation.inventoryGainType.description)
      && ((this.gain && !this.utilService.isNullOrUndefined(itemLocation.itemStorage[0].onHandQty))
        || (this.gain && !this.utilService.isNullOrUndefined(itemLocation.inventoryAccountabilityRecord.quantity)))) {
      valid = false;
      this.notificationService.errorMsg(`Gain Type is required.`);
    }
    return valid;
  }

  private validateItemLoss(itemLocation: InvItemLocation): boolean {
    let valid = true;
    if (this.utilService.isNullOrUndefined(itemLocation.inventoryLossType.description)
      && ((this.loss && !this.utilService.isNullOrUndefined(itemLocation.itemStorage[0].onHandQty))
        || (this.loss && !this.utilService.isNullOrUndefined(itemLocation.inventoryAccountabilityRecord.quantity)))) {
      valid = false;
      this.notificationService.errorMsg(`Loss Type is required.`);
    }
    return valid;
  }

  public getTransferRelationshipConfirmationMessage(): string {
    return 'This item is part of a Prime/Substitute relationship with another item.' +
      '<br/>Would you like to continue with the transfer?';
  }

  public getIncompleteFlagWarningMessages(): string {
    return this.assemblageService.getIncompleteFlagWarningMessages(this.incompleteFlagWarningMessages);
  }

  public saveBusinessEventHistory(assemblageId: string, inventoryRecord: InvRecord, businessEventType: string, quantity?: number,
                                  reasonCode?: string, reasonText?: string, stratificationName?: string, legacyCode?: string): void {
    let businessEventHistoryData: AssemblageBusinessEventInfo[] = [];
    let assemblageBusinessEventInfo: AssemblageBusinessEventInfo = new AssemblageBusinessEventInfo();
    this.assemblageApiService.getAssemblageById(assemblageId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(currentAssemblage => {
        if(currentAssemblage) {
          if(businessEventType === BusinessEventTypeAssemblageEnum.INVENTORY_TRANSFER_GAIN ||
            businessEventType === BusinessEventTypeAssemblageEnum.INVENTORY_TRANSFER_LOSS ||
            businessEventType === BusinessEventTypeAssemblageEnum.DESTRUCTION_LOSS) {
            businessEventHistoryData = this.assemblageService.buildBusinessEventsHistory(currentAssemblage, inventoryRecord, businessEventType);
            this.assemblageApiService.saveBusinessEventsHistory(businessEventHistoryData)
              .pipe(takeUntil(this.destroy$))
              .subscribe(() => {
              });
          } else {
             assemblageBusinessEventInfo = this.assemblageService.buildBusinessEventHistory(currentAssemblage, inventoryRecord, businessEventType,
              quantity, reasonCode, reasonText, stratificationName, legacyCode);
            this.assemblageApiService.saveBusinessEventHistory(assemblageBusinessEventInfo)
              .pipe(takeUntil(this.destroy$))
              .subscribe(() => {
              });
          }
        }
      });
  }
  public onIncompleteClick(assemblageLocation: InvItemLocation) {
    if (!this.merge) {
      if (assemblageLocation.itemStorage[0].incompleteFlag) {
        this.incomplete = true;
      } else {
        this.incomplete = false;
      }
    }
  }

  public setExpirationDateRequired(): void {
    if (this.assemblageItem.expirationType !== AssemblageItemExpirationType.NOT_DETERIORTIVE) {
      this.expirationDateRequired = true;
    } else {
      this.expirationDateRequired = false;
    }
  }
}
