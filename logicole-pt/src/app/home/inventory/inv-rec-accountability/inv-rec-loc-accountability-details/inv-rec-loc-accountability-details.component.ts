import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {InventoryService} from '../../services/inventory.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {StateService} from '@uirouter/angular';
import {LoggerService} from 'app/services/logger/logger.service';
import {RouteConstants} from '@lc-constants/*';
import {InvAccountabilityLog} from '../../models/inv-accountability-log.model';
import {InvGainType} from '../../models/inv-gain-type.model';
import {InvLossType} from '../../models/inv-loss-type.model';
import {InvAccountabilityRecord} from '../../models/inv-accountability-record.model';
import {InventorySystem} from '../../models/inv-system.model';
import {InvDestructionMethod} from '../../models/inv-destruction-method.model';
import {InvStratificationRef} from '../../models/inv-stratification-ref.model';
import {NotificationService} from '@lc-services/*';
import {InvItemStorage} from '../../models/inv-item-storage.model';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {InvRecord} from '../../models/inv-record.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {InventoryStorageLocation} from '../../models/inventory-storage-location.model';
import {ItemQuantity} from '../../models/item.quantity.model';
import {AccountabilityApiService} from '../../services/accountability-api.service';
import {AccountabilityService} from '../../services/accountability.service';
import {LocationService} from '../../services/location.service';
import {LocationApiService} from '../../services/location-api.service';
import {InvDemand} from '../../models/inv-demand.model';
import {InvPipeline} from '../../models/inv-pipeline.model';
import {InvItemLocation} from '../../models/inv-item-location.model';

@Component({
  selector: 'lc-inv-rec-loc-accountability-details',
  templateUrl: 'inv-rec-loc-accountability-details.html'
})
export class InvRecLocAccountabilityDetailsComponent implements OnInit, OnDestroy {

  @Input() public invRecItemLocation: InvItemLocation;

  public shelfQuantity: ItemQuantity = new ItemQuantity();
  public countInProgress: boolean = false;
  public lastAuditDate: Date = null;

  public inventoryAccountabilityLogs: InvAccountabilityLog[] = [];
  public loadingAccountabilityLogs: boolean = false;
  public showRecordDetails: boolean = false;

  public showGainRecord: boolean;
  public showLossRecord: boolean;
  public showDestructRecord: boolean;
  public showTransferRecord: boolean;
  public showCustomerReturnRecord: boolean;
  public showCommercialReturnRecord: boolean;

  public testingGainRecord: boolean = false;
  public testingLossRecord: boolean = false;
  public testingDestructRecord: boolean = false;
  public testingTransferRecord: boolean = false;
  public testingCustomerReturnRecord: boolean = false;
  public testingCommercialReturnRecord: boolean = false;

  public enableGainButton: boolean;
  public enableLossButton: boolean;
  public enableDestructButton: boolean;
  public enableTransferButton: boolean;
  public enableCustomerReturnButton: boolean;
  public enableCommercialReturnButton: boolean;

  public gainTypes: InvGainType[] = [];
  public selectedGainType: InvGainType;
  public gainQuantity: number;
  public gainExternalDocumentNumber: string;
  public gainComments: string;
  public loadingGainTypes: boolean = false;

  public lossTypes: InvLossType[] = [];
  public selectedLossType: InvLossType;
  public lossQuantity: number;
  public lossExternalDocumentNumber: string;
  public lossComments: string;
  public isTransportationRequiredForLoss: boolean;
  public loadingLossTypes: boolean = false;

  public destructionMethods: InvDestructionMethod[];
  public selectedDestructionMethod: InvDestructionMethod;
  public destructionQuantity;
  public destructionExternalDocumentNumber;
  public destructionComments: string;
  public loadingDestructionMethods: boolean = false;

  public stratificationRefs: InvStratificationRef[] = [];
  public stratificationRefsWithQuantities: InvStratificationRef[] = [];
  public lotNumbers: string[] = [];
  public selectedLotNumber: string = null;
  public selectedExpirationDate: Date = new Date();
  public selectedManufacturerDate: Date = new Date();
  public fromItemLocationId: string;
  public selectedstratificationRefFrom: InvStratificationRef;
  public selectedstratificationRefTo: InvStratificationRef;
  public transferQuantity: number;
  // TODO consolidate or differentiate by allowItemStorage
  public selectedTransferStorageArea: InventoryStorageLocation;
  public selectedTransferLocation: InventoryStorageLocation;
  public transferExternalDocumentNumber: string;
  public transferComments: string;
  public loadingStratificationStates: boolean = false;

  public addNewLotNumber: boolean = false;
  public lotNumberButtonText: string = 'Add New Lot Number';

  public selectedItemStorageElement = new InvItemStorage();

  // TODO consolidate or differentiate by InventoryStorageLocation allowItemStorage
  public storageAreas: InventoryStorageLocation[] = [];
  public loadingStorageAreas: boolean = false;
  public inventoryLocations: InventoryStorageLocation[] = [];
  public loadingInventoryLocations: boolean = false;

  public serviceableQty: number;
  public unserviceableQty: number;
  public reparableQty: number;
  public suspendedQty: number;
  public fdaTestingQty: number;
  public fdaQuarantineQty: number;

  public selectedCustomerReturnInventoryOwner: InventorySystem;
  public customerReturnQuantity: number;
  public customerReturnIssueCredit: boolean;
  public customerReturnReduceDemand: boolean;
  public customerReturnUpdateCustomerLocationBalance: boolean;
  public customerReturnReason: string;
  public customerReturnComments: string;

  public inventoryOwners: InventorySystem[] = [];
  public selectedInventoryOwner: InventorySystem;
  public commercialReturnQuantity: number;
  public commercialReturnComments: string;
  public loadingOwners: boolean = false;

  public collapseStratificationDetails: boolean = false;
  public isStratificationDetailsFormEnabled: boolean = true;
  public stratificationDetailsSectionEditable: boolean = false;
  public loadingStratificationDetails: boolean = false;
  public minDate: Date = new Date('January 1, 1900 00:00:00');

  public isPipelineInformationEditable: boolean = false;
  public isDemandHistoryInformationEditable: boolean = false;
  public editDemandHistory: InvDemand = null;
  public editPipelineInfo: InvPipeline = null;
  public savingDemandHistoryInfo: boolean = false;
  public preEditingDemandHistory: Array<InvDemand>;
  public preEditingPipelineInfo: Array<InvPipeline>;
  public savingPipelineInfo: boolean = false;
  public isAddingNewPipelineInfo: boolean = false;
  public pipelineList: Array<InvPipeline>;

  public preEditInvItemStorage: InvItemStorage[] = [];
  public editedInvItemStorage: InvItemStorage[] = [];
  public editInvItemS: InvItemStorage = null;

  public loadingInvItems: boolean = false;

  public gettingInventoryRecords: boolean = false;

  public collapsed: boolean = false;

  protected destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('stratificationDetailsForm', {static: false}) public stratificationDetailsForm: NgForm;
  @ViewChild('gainInformationForm', {static: false}) public gainInformationForm: NgForm;
  @ViewChild('lossInformationForm', {static: false}) public lossInformationForm: NgForm;
  @ViewChild('destructionInformationForm', {static: false}) public destructionInformationForm: NgForm;
  @ViewChild('transferInformationForm', {static: false}) public transferInformationForm: NgForm;
  @ViewChild('customerReturnInformationForm', {static: false}) public customerReturnInformationForm: NgForm;
  @ViewChild('commercialReturnInformationForm', {static: false}) public commercialReturnInformationForm: NgForm;

  // TODO: get the return Reason from BT call.. use enum
  public returnReason: string[] = [
    'EXCESS',
    'NO LONGER NEEDED',
    'SUSPENDED',
    'UNSERVICEABLE'
  ];

  @ViewChild('invItemStorageWrapper', {static: true})
  public invItemStorageWrapper: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'invItemStorageWrapper',
    title: 'Item Record Details',
    filterSettings: {
      filterFields: [
        {name: 'stratificationRef.name', label: 'Stratification', selected: true},
        {name: 'lotNumber', label: 'Lot Number', selected: true},
        {name: 'expirationDate', label: 'Expiration Date', selected: true},
        {name: 'manufacturerDate', label: 'Manufacturer Date', selected: true},
        {name: 'onHandQty', label: 'Quantity', selected: true},
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'stratificationRef.name', label: 'Stratification'},
        {name: 'lotNumber', label: 'Lot Number'},
        {name: 'expirationDate', label: 'Expiration Date'},
        {name: 'manufacturerDate', label: 'Manufacturer Date'},
        {name: 'onHandQty', label: 'Quantity'},
      ],
      defaultSortField: 'stratificationRef.name',
      sortDirection: ''
    },
    dataFields: [
      {name: 'stratificationRef.name', label: 'Stratification', sortable: true, filterable: true, exportable: true},
      {name: 'lotNumber', label: 'Lot Number', sortable: true, filterable: true, exportable: true},
      {name: 'expirationDate', label: 'Expiration Date', sortable: true, filterable: true, exportable: true},
      {name: 'manufacturerDate', label: 'Manufacturer Date', sortable: true, filterable: true, exportable: true},
      {name: 'onHandQty', label: 'Quantity', sortable: true, filterable: true, exportable: true}
    ],

    exportSettings: {
      columns: [
        {header: 'Stratification', fieldName: 'stratificationRef.name'},
        {header: 'Lot Number', fieldName: 'lotNumber'},
        {header: 'Expiration Date', fieldName: 'expirationDate'},
        {header: 'Manufacturer Date', fieldName: 'manufacturerDate'},
        {header: 'Quantity', fieldName: 'onHandQty'},
      ],
      generateHeaders: false,
      fileName: 'invItemStorageDetails',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    isCollapsible: false
  };

  @ViewChild(`demandPlanningTableWrapper`, {static: true})
  public demandPlanningTableWrapper: LcDataWrapperComponent;
  public demandPlanningTableWrapperSettings: LcDataWrapperSettings = {
    id: `demandPlanningTableWrapper`,
    title: `Demand Planning`,
    dataFields: [
      {name: 'demandDateStr', label: 'Demand Date', sortable: true, filterable: true, exportable: true},
      {name: 'demandQty', label: 'Demand Quantity', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: false,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };
  public demandPlanningPagingSelections: number[] = [10, 25, 50, 75, 100];

  private createNewHeaderButton: LcHeaderButton = {
    text: 'New',
    actionId: 'Create New',
    icon: 'fa-plus'
  };
  public invItemStoragePagingSelections: number[] = [10, 25, 50, 75, 100];

  public pipelineInformationPagingSelections: number[] = [10, 25, 50, 75, 100];

  constructor(public inventoryService: InventoryService,
              private inventoryApiService: InventoryApiService,
              private locationApiService: LocationApiService,
              public locationService: LocationService,
              private navigationService: StateNavigationService,
              private stateService: StateService,
              private logger: LoggerService,
              private accountabilityApiService: AccountabilityApiService,
              private accountabilityService: AccountabilityService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              public datePipe: DmlesDatePipe) {
  }

  public ngOnInit() {
    // TODO clean up - way too much happening here...
    this.loadingGainTypes = true;
    this.gainTypes = [];
    this.accountabilityApiService.getGainTypes().pipe(
      tap(() => {
        this.loadingGainTypes = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InvGainType[]) => {
      // this.logger.debug(`getGainTypes() - result = ${JSON.stringify(result)}`);
      this.accountabilityService.gainTypes = result;
      this.gainTypes = result;
      // this.logger.debug(`getGainTypes() this.gainTypes = ${JSON.stringify(this.gainTypes)}`);
      this.selectedGainType = this.accountabilityService.gainTypes[0];
    });

    this.loadingLossTypes = true;
    this.lossTypes = [];
    this.accountabilityApiService.getLossTypes().pipe(
      tap(() => {
        this.loadingLossTypes = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InvLossType[]) => {
      // this.logger.debug(`getLossTypes() - result = ${JSON.stringify(result)}`);
      this.accountabilityService.lossTypes = result;
      this.lossTypes = result;
      this.selectedLossType = this.accountabilityService.lossTypes[0];
    });

    this.loadingDestructionMethods = true;
    this.destructionMethods = [];
    this.accountabilityApiService.getDestructionMethods().pipe(
      tap(() => {
        this.loadingDestructionMethods = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InvDestructionMethod[]) => {
      // this.logger.debug(`getDestructionMethods() - result = ${JSON.stringify(result)}`);
      this.destructionMethods = result;
      // this.logger.debug(`getDestructionMethods() this.destructionMethods = ${JSON.stringify(this.destructionMethods)}`);
      this.selectedDestructionMethod = this.destructionMethods[0];
    });

    this.loadingStratificationStates = true;
    this.stratificationRefs = [];
    this.inventoryApiService.getStratificationStates().pipe(
      tap(() => {
        this.loadingStratificationStates = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InvStratificationRef[]) => {
      // this.logger.debug(`getStratificationStates() - result = ${JSON.stringify(result)}`);
      this.stratificationRefs = result;
      // this.logger.debug(`getStratificationStates() this.getStratificationStates = ${JSON.stringify(this.stratificationRefs)}`);
      if (this.stratificationRefs && this.stratificationRefs.length > 0) {
        this.determineStratificationRefsWithQuantities();
      }
      this.initializeSelectedstratificationRefTo();
      this.initializeSelectedstratificationRefFrom();
    });

    this.loadingStorageAreas = true;
    this.storageAreas = [];
    let inventoryOwnerId = '';
    if (!this.utilService.isNullOrEmpty(this.inventoryService.getSelectedInventoryRecord().inventorySystemRef)) {
      inventoryOwnerId = this.inventoryService.getSelectedInventoryRecord().inventorySystemRef.id;
    }
    this.locationApiService.getStorageLocationsByParentId(inventoryOwnerId).pipe(
      tap(() => {
        this.loadingStorageAreas = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InventoryStorageLocation[]) => {
      // this.logger.debug(`getStorageLocationsByParentId() - result = ${JSON.stringify(result)}`);
      this.storageAreas = this.utilService.sortByName(result, 'name');
      this.selectedTransferStorageArea = this.storageAreas[0];
      for (let i = 0; i < this.storageAreas.length; i++) {
        if (this.inventoryService.getSelectedInventoryItemLocation().locationRef.name === this.storageAreas[i].name) {
          this.selectedTransferStorageArea = this.storageAreas[i];
        }
      }

      this.loadingInventoryLocations = true;
      this.inventoryLocations = [];
    });

    this.loadingOwners = true;
    this.inventoryOwners = [];
    this.locationService.getInventorySystems().pipe(
      tap(() => {
        this.loadingOwners = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InventorySystem[]) => {
      // this.logger.debug(`getInventorySystems() - result = ${JSON.stringify(result)}`);
      this.locationService.processInventorySystems(result);
      this.inventoryOwners = result;
      // this.logger.debug(`getOwners() this.inventoryOwners = ${JSON.stringify(this.inventoryOwners)}`);
      this.selectedInventoryOwner = this.inventoryOwners[0];
      this.selectedCustomerReturnInventoryOwner = this.inventoryOwners[0];
    });

    this.showGainRecord = false;
    this.showLossRecord = false;
    this.showDestructRecord = false;
    this.showTransferRecord = false;
    this.showCustomerReturnRecord = false;
    this.showCommercialReturnRecord = false;

    this.showAccountabilityButtons();
    this.initializeAccountabilityFields();
    this.refreshSelectedInventoryRecord();
    this.getInvItemStorageDetails();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public refreshSelectedInventoryRecord() {
    this.collapseStratificationDetails = false;

    this.gettingInventoryRecords = true;

    this.determineValuesAssociatedWithServiceableItemStorage();

    this.getAccountabilityLogsGivenItemLocationId(this.inventoryService.selectedInventoryItemLocation.itemLocationIdentifier);

    this.determineStratificationRefsWithQuantities();

    this.initializeAccountabilityFields();

  }

  public updateInventoryLocations(): void {
    this.loadingInventoryLocations = true;
    this.inventoryLocations = [];
    this.locationApiService.getStorageLocationsByParentId(this.selectedTransferStorageArea.id).pipe(
      tap(() => {
        this.loadingInventoryLocations = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InventoryStorageLocation[]) => {
      this.inventoryLocations = this.utilService.sortByName(result, 'name');
      // this.logger.debug(`getInventoryLocationsByStorageId() this.locations = ${JSON.stringify(this.inventoryLocations)}`);
      this.selectedTransferLocation = this.inventoryLocations[0];
    });
  }

  private getAccountabilityLogsGivenItemLocationId(itemLocationId: string) {
    this.loadingAccountabilityLogs = true;
    this.inventoryAccountabilityLogs = [];
    this.accountabilityApiService.getAccountabilityLogsByItemLocationId(itemLocationId).pipe(
      tap(() => {
        this.loadingAccountabilityLogs = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InvAccountabilityLog[]) => {
      this.inventoryAccountabilityLogs = result;
      // this.logger.debug(`this.inventoryAccountabilityLogs = ${JSON.stringify(this.inventoryAccountabilityLogs)}`);

    });
  }

  private determineValuesAssociatedWithServiceableItemStorage(): void {
    // this.logger.debug(`this.inventoryService.getSelectedInventoryItemLocation() = ${JSON.stringify(this.inventoryService.getSelectedInventoryItemLocation())}`);
    this.shelfQuantity = this.inventoryService.selectedInventoryItemLocation.locationTotalOnHandBalance;
    for (let i = 0; i < this.inventoryService.selectedInventoryItemLocation.itemStorage.length; i++) {
      if (this.inventoryService.selectedInventoryItemLocation.itemStorage[i].stratificationRef.name === 'Operating Serviceable') {

        this.countInProgress = this.inventoryService.selectedInventoryItemLocation.itemStorage[i].countInProgress;
        // this.logger.debug(`determineValuesAssociatedWithServiceableItemStorage() this.countInProgress = ${JSON.stringify(this.countInProgress)}`);

        this.lastAuditDate = this.inventoryService.selectedInventoryItemLocation.itemStorage[i].lastAuditDate;
        // this.logger.debug(`determineValuesAssociatedWithServiceableItemStorage() this.lastAuditDate = ${JSON.stringify(this.lastAuditDate)}`);
      }
    }
  }

  private retrieveItemStorageId(stratificationStateName: string, lotNumber = null): string {
    let returnedItemStorageId = null;
    for (let i = 0; i < this.inventoryService.selectedInventoryItemLocation.itemStorage.length; i++) {
      if (this.inventoryService.selectedInventoryItemLocation.itemStorage[i].stratificationRef.name === stratificationStateName &&
        this.inventoryService.selectedInventoryItemLocation.itemStorage[i].lotNumber === lotNumber) {
        returnedItemStorageId = this.inventoryService.selectedInventoryItemLocation.itemStorage[i].itemStorageIdentifier;
        break;
      }
    }
    // this.logger.debug(`retrieveItemStorageId() returnedItemStorageId = ${JSON.stringify(returnedItemStorageId)}`);
    return returnedItemStorageId;
  }

  public compareTypebyId(t1: InvGainType, t2: InvGainType) {
    return t1 && t2 ? t1.id === t2.id : t1 === t2;
  }

  public compareOwnerbyId(o1: InventorySystem, o2: InventorySystem) {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  public compareById(s1, s2) {
    return s1 && s2 ? s1.id === s2.id : s1 === s2;
  }

  public initializeAccountabilityFields() {
    // common to all accountability types
    this.initializeSelectedstratificationRefTo();
    this.determineLotNumbers('Operating Serviceable');
    this.determineLotInfo(this.selectedLotNumber);

    this.initializeGainFields();
    this.initializeLossFields();
    this.initializeDestructionFields();
    this.initializeTransferFields();
    this.initializeCustomerReturnFields();
    this.initializeCommercialReturnFields();
  }

  public initializeGainFields() {
    this.gainQuantity = 1;
    this.gainExternalDocumentNumber = '';
    this.gainComments = '';
    this.fromItemLocationId = this.inventoryService.getSelectedInventoryItemLocation().itemLocationIdentifier;
  }

  public initializeLossFields() {
    this.lossQuantity = 1;
    this.lossExternalDocumentNumber = '';
    this.lossComments = '';
    this.isTransportationRequiredForLoss = false;
    this.fromItemLocationId = this.inventoryService.getSelectedInventoryItemLocation().itemLocationIdentifier;
  }

  public initializeDestructionFields() {
    this.destructionQuantity = 1;
    this.destructionExternalDocumentNumber = '';
    this.destructionComments = '';
  }

  public initializeTransferFields() {
    this.transferQuantity = 1;
    this.transferExternalDocumentNumber = '';
    this.transferComments = '';
    this.fromItemLocationId = this.inventoryService.getSelectedInventoryItemLocation().itemLocationIdentifier;
  }

  public initializeCustomerReturnFields() {
    this.customerReturnQuantity = 1;
    this.customerReturnIssueCredit = false;
    this.customerReturnReduceDemand = false;
    this.customerReturnUpdateCustomerLocationBalance = false;
    this.customerReturnReason = this.returnReason[0];
    this.customerReturnComments = '';
  }

  public initializeCommercialReturnFields() {
    this.commercialReturnQuantity = 1;
    this.commercialReturnComments = '';
  }

  public determineStratificationRefsWithQuantities() {
    this.stratificationRefsWithQuantities = [];
    for (const stratificationRef of this.stratificationRefs) {
      this.getStratificationStateCounts(this.inventoryService.getSelectedInventoryRecord().id, this.inventoryService.getSelectedInventoryItemLocation().itemLocationIdentifier, stratificationRef);
    }
    // this.logger.debug(`initializeStratificationCounts() this.stratificationRefsWithQuantities = ${JSON.stringify(this.stratificationRefsWithQuantities)}`);
  }

  public getStratificationStateCounts(inventoryRecordId: string, itemLocationId: string, stratificationRef: InvStratificationRef) {
    // this.logger.debug(`getStratificationCounts(${JSON.stringify(inventoryRecordId)}, ${JSON.stringify(itemLocationId)}, ${JSON.stringify(stratificationRef)}`);
    this.inventoryService.getStratificationCounts(inventoryRecordId, itemLocationId, stratificationRef.name).then(result => {
      // this.logger.debug(`getStratificationStateCounts() this.stratificationRefsWithQuantities = ${JSON.stringify(result)}`);
      if (result > 0) {
        this.stratificationRefsWithQuantities.push(stratificationRef);
         // this.logger.debug(`getStratificationStateCounts() this.stratificationRefsWithQuantities = ${JSON.stringify(this.stratificationRefsWithQuantities)}`);
        this.initializeSelectedstratificationRefFrom();
      }
      if (stratificationRef.name === 'Operating Serviceable') {
        this.serviceableQty = result;
         // this.logger.debug(`getStratificationCounts() this.serviceableQty = ${JSON.stringify(this.serviceableQty)}`);
      } else if (stratificationRef.name === 'Operating Unserviceable') {
        this.unserviceableQty = result;
         // this.logger.debug(`getStratificationCounts() this.unserviceableQty = ${JSON.stringify(this.unserviceableQty)}`);
      } else if (stratificationRef.name === 'Operating Reparable') {
        this.reparableQty = result;
         // this.logger.debug(`getStratificationCounts() this.reparableQty = ${JSON.stringify(this.reparableQty)}`);
      } else if (stratificationRef.name === 'Operating Suspended') {
        this.suspendedQty = result;
         // this.logger.debug(`getStratificationCounts() this.suspendedQty = ${JSON.stringify(this.suspendedQty)}`);
      } else if (stratificationRef.name === 'Operating FDA Testing') {
        this.fdaTestingQty = result;
         // this.logger.debug(`getStratificationCounts() this.fdaTestingQty = ${JSON.stringify(this.fdaTestingQty)}`);
      } else if (stratificationRef.name === 'Operating FDA Quarantine') {
        this.fdaQuarantineQty = result;
         // this.logger.debug (`getStratificationCounts() this.fdaQuarantineQty = ${JSON.stringify(this.fdaQuarantineQty)}`);
      }
    }, error => {
      this.serviceableQty = 0;
      this.unserviceableQty = 0;
      this.reparableQty = 0;
      this.suspendedQty = 0;
      this.fdaTestingQty = 0;
      this.fdaQuarantineQty = 0;
      this.notificationService.errorMsg('Error fetching the stratification state counts');
    });
  }

  public initializeSelectedstratificationRefTo() {
    this.selectedstratificationRefTo = this.stratificationRefs[0];
    for (let i = 0; i < this.stratificationRefs.length; i++) {
      if (this.stratificationRefs[i].name === 'Operating Serviceable') {
        this.selectedstratificationRefTo = this.stratificationRefs[i];
        break;
      }
    }
  }

  public initializeSelectedstratificationRefFrom() {
    if (!this.showRecordDetails) {
      this.selectedstratificationRefFrom = this.stratificationRefs[0];
      this.initializeQuantities();
      this.determineLotNumbers(this.selectedstratificationRefFrom.name);
    }
  }

  public determineLotNumbers(stratificationStateName: string) {
    // this.logger.debug(`determineLotNumbers() stratificationStateName = ${JSON.stringify(stratificationStateName)}`);
    this.lotNumbers = [];
    this.selectedLotNumber = null;
    for (let i = 0; i < this.inventoryService.getSelectedInventoryItemLocation().itemStorage.length; i++) {
      if (this.inventoryService.getSelectedInventoryItemLocation().itemStorage[i].stratificationRef.name === stratificationStateName) {
        const lotNumber: string = this.inventoryService.getSelectedInventoryItemLocation().itemStorage[i].lotNumber;
        if (lotNumber) {
          this.lotNumbers.push(lotNumber);
        } else {
          this.lotNumbers.push('none');
        }
      }
    }
    if (this.lotNumbers.length > 0) {
      this.addNewLotNumber = false;
      this.selectedLotNumber = this.lotNumbers[0];
      this.lotNumberButtonText = 'Add New Lot Number';
    } else {
      this.addNewLotNumber = true;
      this.lotNumberButtonText = 'Use Existing Lot Number';
    }
    this.determineLotInfo(this.selectedLotNumber);
    // this.logger.debug(`determineLotNumbers() this.lotNumbers = ${JSON.stringify(this.lotNumbers)}`);
    // this.logger.debug(`determineLotNumbers() this.selectedLotNumber = ${this.selectedLotNumber}`);
  }

  public determineLotInfo(lotNumber: string) {
    // this.logger.debug(`determineLotInfo() lotNumber = ${JSON.stringify(lotNumber)}`);
    this.selectedExpirationDate = null;
    this.selectedManufacturerDate = null;
    for (let i = 0; i < this.inventoryService.getSelectedInventoryItemLocation().itemStorage.length; i++) {
      if (this.inventoryService.getSelectedInventoryItemLocation().itemStorage[i].lotNumber === lotNumber) {
        this.selectedExpirationDate = new Date(this.inventoryService.getSelectedInventoryItemLocation().itemStorage[i].expirationDate);
        this.selectedManufacturerDate = new Date(this.inventoryService.getSelectedInventoryItemLocation().itemStorage[i].manufacturerDate);
      }
    }
  }

  public toggleAddNewLotNumber() {
    // this.logger.debug(`toggleAddNewLotNumber()`);
    this.addNewLotNumber = !this.addNewLotNumber;
    if (this.addNewLotNumber) {
      this.selectedLotNumber = null;
      this.selectedExpirationDate = null;
      this.selectedManufacturerDate = null;
      this.lotNumberButtonText = 'Use Existing Lot Number';
    } else {
      if (this.selectedstratificationRefTo.name) {
        this.determineLotNumbers(this.selectedstratificationRefTo.name);
      } else {
        this.determineLotNumbers('Operating Serviceable');
      }
      this.lotNumberButtonText = 'Add New Lot Number';
    }
  }

  public initializeLossQuantity(): void {
    this.lossQuantity = 1;
  }

  public initializeDestructionQuantity(): void {
    this.destructionQuantity = 1;
  }

  public initializeTransferQuantity(): void {
    this.transferQuantity = 1;
  }

  public initializeQuantities(): void {
    this.destructionQuantity = 1;
    this.transferQuantity = 1;
    this.transferQuantity = 1;
  }

  public determineMaxQty(): number {
    let returnValue = 10;
    if (this.selectedstratificationRefFrom) {
      if (this.selectedstratificationRefFrom.name === 'Operating Serviceable') {
        returnValue = this.serviceableQty;
      } else if (this.selectedstratificationRefFrom.name === 'Operating Unserviceable') {
        returnValue = this.unserviceableQty;
      } else if (this.selectedstratificationRefFrom.name === 'Operating Reparable') {
        returnValue = this.reparableQty;
      } else if (this.selectedstratificationRefFrom.name === 'Operating Suspended') {
        returnValue = this.suspendedQty;
      } else if (this.selectedstratificationRefFrom.name === 'Operating FDA Testing') {
        returnValue = this.fdaTestingQty;
      } else if (this.selectedstratificationRefFrom.name === 'Operating FDA Quarantine') {
        returnValue = this.fdaQuarantineQty;
      }
    }
    return returnValue;
  }

  public gainItem(): void {
    this.showGainRecord = true;
    this.showLossRecord = false;
    this.showDestructRecord = false;
    this.showTransferRecord = false;
    this.showCustomerReturnRecord = false;
    this.showCommercialReturnRecord = false;
    this.selectedGainType = this.accountabilityService.gainTypes[0];
    // this.initializeGainFields();
    this.initializeAccountabilityFields();
  }

  public showGainReadOnly(): boolean {
    return this.showGainRecord;
  }

  public recordGain(): void {
    if (this.isFormValid(this.gainInformationForm)) {
      const accountabilityRecord: InvAccountabilityRecord = new InvAccountabilityRecord();

      accountabilityRecord.inventoryRecordId = this.inventoryService.getSelectedInventoryRecord().id;
      accountabilityRecord.gainTypeId = this.selectedGainType.id;
      accountabilityRecord.fromItemLocationId = this.fromItemLocationId;
      accountabilityRecord.fromStratificationRef = new InvStratificationRef(this.selectedstratificationRefTo);
      accountabilityRecord.lotNumber = this.getSelectedLotNumber(this.selectedLotNumber);
      accountabilityRecord.expirationDate = this.selectedExpirationDate;
      accountabilityRecord.manufacturerDate = this.selectedManufacturerDate;
      accountabilityRecord.storageRecordId = this.retrieveItemStorageId(accountabilityRecord.fromStratificationRef.name, this.selectedLotNumber);
      accountabilityRecord.quantity = this.gainQuantity;
      accountabilityRecord.externalDocument = this.gainExternalDocumentNumber;
      accountabilityRecord.comments = this.gainComments;

      // this.logger.debug(`recordGain accountabilityRecord = ${JSON.stringify(accountabilityRecord)}`);

      this.accountabilityApiService.recordGain(accountabilityRecord).pipe(
        takeUntil(this.destroy$)
      ).subscribe((result: number) => {
        // currently the BT call returns 0 when all is well
        if (result === 0) {
          // this.logger.debug(`recordGain result = ${JSON.stringify(result)}`);

          this.notificationService.successMsg('The gain has been successfully recorded');

          this.refreshSelectedInventoryRecord();
        } else {
          this.notificationService.errorMsg('Error recording the gain');
        }
        this.showGainRecord = false;
      });
    }
  }

  public lossItem(): void {
    this.showLossRecord = true;
    this.showGainRecord = false;
    this.showDestructRecord = false;
    this.showTransferRecord = false;
    this.showCustomerReturnRecord = false;
    this.showCommercialReturnRecord = false;
    // this.initializeLossFields();
    this.initializeAccountabilityFields();
  }

  public showLossReadOnly(): boolean {
    return this.showLossRecord;
  }

  public recordLoss(): void {
    if (this.isFormValid(this.lossInformationForm)) {
      const accountabilityRecord: InvAccountabilityRecord = new InvAccountabilityRecord();

      accountabilityRecord.inventoryRecordId = this.inventoryService.getSelectedInventoryRecord().id;
      accountabilityRecord.lossTypeId = this.selectedLossType.id;
      accountabilityRecord.fromItemLocationId = this.fromItemLocationId;
      accountabilityRecord.fromStratificationRef = new InvStratificationRef(this.selectedstratificationRefFrom);
      accountabilityRecord.lotNumber = this.getSelectedLotNumber(this.selectedLotNumber);
      accountabilityRecord.storageRecordId = this.retrieveItemStorageId(accountabilityRecord.fromStratificationRef.name, this.selectedLotNumber);
      accountabilityRecord.quantity = this.lossQuantity;
      accountabilityRecord.externalDocument = this.lossExternalDocumentNumber;
      accountabilityRecord.comments = this.lossComments;
      accountabilityRecord.transportRequired = this.isTransportationRequiredForLoss;

      // this.logger.debug(`recordLoss lossType = ${JSON.stringify(this.selectedLossType)}`);
      // this.logger.debug(`recordLoss accountabilityRecord = ${JSON.stringify(accountabilityRecord)}`);

      this.accountabilityApiService.recordLoss(accountabilityRecord).pipe(
        takeUntil(this.destroy$)
      ).subscribe((result: number) => {
        // currently the BT call returns 0 when all is well
        if (result === 0) {
          // this.logger.debug(`recordLoss result = ${JSON.stringify(result)}`);

          this.notificationService.successMsg('The loss has been successfully recorded');

          this.refreshSelectedInventoryRecord();
        } else {
          this.notificationService.errorMsg('Error recording the loss');
        }
        this.showLossRecord = false;
      });
    }
  }

  public destructItem(): void {
    this.showLossRecord = false;
    this.showGainRecord = false;
    this.showDestructRecord = true;
    this.showTransferRecord = false;
    this.showCustomerReturnRecord = false;
    this.showCommercialReturnRecord = false;
    // this.initializeDestructionFields();
    this.initializeAccountabilityFields();
    this.selectedDestructionMethod = this.destructionMethods[0];
  }

  public showDestructReadOnly(): boolean {
    return this.showDestructRecord;
  }

  public recordDestruction(): void {
    if (this.isFormValid(this.destructionInformationForm)) {
      const accountabilityRecord: InvAccountabilityRecord = new InvAccountabilityRecord();

      accountabilityRecord.inventoryRecordId = this.inventoryService.getSelectedInventoryRecord().id;
      accountabilityRecord.destructMethodId = this.selectedDestructionMethod.id;
      accountabilityRecord.fromItemLocationId = this.fromItemLocationId;
      accountabilityRecord.fromStratificationRef = new InvStratificationRef(this.selectedstratificationRefFrom);
      accountabilityRecord.lotNumber = this.getSelectedLotNumber(this.selectedLotNumber);
      accountabilityRecord.storageRecordId = this.retrieveItemStorageId(accountabilityRecord.fromStratificationRef.name, this.selectedLotNumber);
      accountabilityRecord.quantity = this.destructionQuantity;
      accountabilityRecord.externalDocument = this.destructionExternalDocumentNumber;
      accountabilityRecord.comments = this.destructionComments;

      this.accountabilityApiService.recordDestruction(accountabilityRecord).pipe(
        takeUntil(this.destroy$)
      ).subscribe((result: number) => {
        // currently the BT call returns 0 when all is well
        if (result === 0) {
          // this.logger.debug(`recordDestruction result = ${JSON.stringify(result)}`);

          this.notificationService.successMsg('The destruction has been successfully recorded');

          this.refreshSelectedInventoryRecord();
        } else {
          this.notificationService.errorMsg('Error recording the destruction');
        }
        this.showDestructRecord = false;
      });
    }
  }

  public transferItem(): void {
    this.showLossRecord = false;
    this.showGainRecord = false;
    this.showDestructRecord = false;
    this.showTransferRecord = true;
    this.showCustomerReturnRecord = false;
    this.showCommercialReturnRecord = false;
    // this.initializeTransferFields();
    this.initializeAccountabilityFields();
  }

  public showTransferReadOnly(): boolean {
    return this.showTransferRecord;
  }

  public recordTransfer(): void {
    if (this.isFormValid(this.transferInformationForm)) {
      const accountabilityRecord: InvAccountabilityRecord = new InvAccountabilityRecord();
      accountabilityRecord.inventoryRecordId = this.inventoryService.getSelectedInventoryRecord().id;
      accountabilityRecord.quantity = this.transferQuantity;
      accountabilityRecord.externalDocument = this.transferExternalDocumentNumber;
      accountabilityRecord.comments = this.transferComments;
      accountabilityRecord.fromItemLocationId = this.fromItemLocationId;
      accountabilityRecord.fromStratificationRef = new InvStratificationRef(this.selectedstratificationRefFrom);
      accountabilityRecord.lotNumber = this.getSelectedLotNumber(this.selectedLotNumber);
      accountabilityRecord.storageRecordId = this.retrieveItemStorageId(accountabilityRecord.fromStratificationRef.name, this.selectedLotNumber);
      accountabilityRecord.transferToStratificationRef = new InvStratificationRef(this.selectedstratificationRefTo);
      accountabilityRecord.transferToStorageAreaId = this.selectedTransferStorageArea ? this.selectedTransferStorageArea.id : '';
      accountabilityRecord.transferToLocationId = this.selectedTransferLocation ? this.selectedTransferLocation.id : '';

      // this.logger.debug(`recordTransfer accountabilityRecord = ${JSON.stringify(accountabilityRecord)}`);

      this.accountabilityApiService.transferQuantity(accountabilityRecord).pipe(
        takeUntil(this.destroy$)
      ).subscribe((result: InvRecord) => {
        // currently the BT call returns 0 when all is well
        if (result !== null) {
          this.inventoryService.selectedInventoryRecord = result;
          // this.logger.debug(`recordTransfer result = ${JSON.stringify(result)}`);

          this.notificationService.successMsg('The transfer has been successfully recorded');

          this.refreshSelectedInventoryRecord();
        } else {
          this.notificationService.errorMsg('Error recording the transfer');
        }
        this.showTransferRecord = false;
      });
    }
  }

  public customerReturnItem(): void {
    this.showCustomerReturnRecord = true;
    this.showGainRecord = false;
    this.showLossRecord = false;
    this.showDestructRecord = false;
    this.showTransferRecord = false;
    this.showCommercialReturnRecord = false;
    // this.initializeCustomerReturnFields();
    this.initializeAccountabilityFields();

    this.selectedLotNumber = null;
    this.selectedExpirationDate = null;
    this.selectedManufacturerDate = null;
  }

  public showCustomerReturnReadOnly(): boolean {
    return this.showCustomerReturnRecord;
  }

  public recordCustomerReturn(): void {
    if (this.isFormValid(this.customerReturnInformationForm)) {
      const accountabilityRecord: InvAccountabilityRecord = new InvAccountabilityRecord();

      // this.logger.debug(`recordCustomerReturn() this.selectedCustomerReturnInventoryOwner = ${JSON.stringify(this.selectedCustomerReturnInventoryOwner)}`);

      accountabilityRecord.inventoryRecordId = this.inventoryService.getSelectedInventoryRecord().id;
      // accountabilityRecord.storageRecordId = this.retrieveItemStorageId('Operating Serviceable', this.selectedLotNumber);
      accountabilityRecord.storageRecordId = this.retrieveItemStorageId(accountabilityRecord.fromStratificationRef.name, this.selectedLotNumber);
      accountabilityRecord.lotNumber = this.getSelectedLotNumber(this.selectedLotNumber);
      accountabilityRecord.expirationDate = this.selectedExpirationDate;
      accountabilityRecord.manufacturerDate = this.selectedManufacturerDate;
      accountabilityRecord.quantity = this.customerReturnQuantity;
      accountabilityRecord.comments = this.customerReturnComments;
      // accountabilityRecord.returnCustomerNodeRef = this.selectedCustomerReturnInventoryOwner.currentNodeRef;
      accountabilityRecord.issueCustomerCredit = this.customerReturnIssueCredit;
      accountabilityRecord.reduceCustomerDemand = this.customerReturnReduceDemand;
      accountabilityRecord.updateCustomerLocationBalance = this.customerReturnUpdateCustomerLocationBalance;
      accountabilityRecord.customerReturnReason = this.customerReturnReason;
      const inventorySystem = this.inventoryOwners.filter(f => f.id === this.selectedCustomerReturnInventoryOwner.id)[0];
      accountabilityRecord.returnCustomerNodeRef = inventorySystem ? inventorySystem.nodeRef : null;

      this.accountabilityApiService.recordCustomerReturn(accountabilityRecord).pipe(
        takeUntil(this.destroy$)
      ).subscribe((result: number) => {
        // currently the BT call returns 0 when all is well
        if (result === 0) {
          // this.logger.debug(`recordCustomerReturn result = ${JSON.stringify(result)}`);

          this.notificationService.successMsg('The customer return has been successfully recorded');

          this.refreshSelectedInventoryRecord();
        } else {
          this.notificationService.errorMsg('There was a problem recording the Customer Return.');
        }
        this.showCustomerReturnRecord = false;
      });
    }
  }

  public commercialReturnItem(): void {
    this.showCommercialReturnRecord = true;
    this.showGainRecord = false;
    this.showLossRecord = false;
    this.showDestructRecord = false;
    this.showTransferRecord = false;
    this.showCustomerReturnRecord = false;
    // this.initializeCommercialReturnFields();
    this.initializeAccountabilityFields();
  }

  public showCommercialReturnReadOnly(): boolean {
    return this.showCommercialReturnRecord;
  }

  public recordCommercialReturn(): void {
    if (this.isFormValid(this.commercialReturnInformationForm)) {
      const accountabilityRecord: InvAccountabilityRecord = new InvAccountabilityRecord();

      let commercialReturnLossTypeId = '';
      for (let i = 0; i < this.lossTypes.length; i++) {
        if (this.lossTypes[i].code === 'CRL') {
          commercialReturnLossTypeId = this.lossTypes[i].id;
        }
      }

      // this.logger.debug(`recordCommercialReturn() this.selectedInventoryOwner = ${JSON.stringify(this.selectedInventoryOwner)}`);

      accountabilityRecord.inventoryRecordId = this.inventoryService.getSelectedInventoryRecord().id;
      accountabilityRecord.storageRecordId = this.retrieveItemStorageId('Operating Serviceable', this.selectedLotNumber);
      accountabilityRecord.lossTypeId = commercialReturnLossTypeId;
      accountabilityRecord.lotNumber = this.getSelectedLotNumber(this.selectedLotNumber);
      accountabilityRecord.quantity = this.commercialReturnQuantity;
      accountabilityRecord.externalDocument = '';
      accountabilityRecord.comments = this.commercialReturnComments;
      accountabilityRecord.transportRequired = false;
      // accountabilityRecord.returnCustomerNodeRef = this.selectedInventoryOwner.currentNodeRef;
      const inventorySystem = this.inventoryOwners.filter(f => f.id === this.inventoryService.getSelectedInventoryRecord().inventorySystemRef.id)[0];
      accountabilityRecord.returnCustomerNodeRef = inventorySystem ? inventorySystem.nodeRef : null;

      // this.logger.debug(`recordCommercialReturn accountabilityRecord = ${JSON.stringify(accountabilityRecord)}`);

      this.accountabilityApiService.recordCommercialReturn(accountabilityRecord).pipe(
        takeUntil(this.destroy$)
      ).subscribe((result: number) => {
        // currently the BT call returns 0 when all is well
        if (result === 0) {
          // this.logger.debug(`recordCommercialReturn result = ${JSON.stringify(result)}`);

          this.notificationService.successMsg('The commercial return has been successfully recorded');

          this.refreshSelectedInventoryRecord();
        } else {
          this.notificationService.errorMsg('Error recording the commercial return');
        }
        this.showCommercialReturnRecord = false;
      });
    }
  }

  public closeAccountableAction(): void {
    this.showGainRecord = false;
    this.showLossRecord = false;
    this.showDestructRecord = false;
    this.showTransferRecord = false;
    this.showCustomerReturnRecord = false;
    this.showCommercialReturnRecord = false;
  }

  public goToEditLocationDetails() {
  }

  public goBack(): void {
    if (this.stateService.includes(RouteConstants.INVENTORY_MANAGEMENT.name)) {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_ACCOUNTABILITY_DETAILS_FROM_INVENTORY_MANAGEMENT);
    } else {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_ACCOUNTABILITY_DETAILS);
    }
  }

  public actionTypeSelect(actionType) {
    if (actionType === 'gain') {
      this.gainItem();
    } else if (actionType === 'loss') {
      this.lossItem();
    } else if (actionType === 'destruction') {
      this.destructItem();
    } else if (actionType === 'transfer') {
      this.transferItem();
    } else if (actionType === 'return') {
      this.customerReturnItem();
    } else if (actionType === 'commercial') {
      this.commercialReturnItem();
    } else {
      this.closeAccountableAction();
    }
  }

  public showAccountabilityButtons(): void {
    this.enableGainButton = true;
    this.enableLossButton = true;
    this.enableDestructButton = true;
    this.enableTransferButton = true;
    this.enableCustomerReturnButton = true;
    this.enableCommercialReturnButton = true;
  }

  public showGainButton(): boolean {
    return this.enableGainButton;
  }

  public showLossButton(): boolean {
    return this.enableLossButton;
  }

  public showDestructButton(): boolean {
    return this.enableDestructButton;
  }

  public showTransferButton(): boolean {
    return this.enableTransferButton;
  }

  public showCustomerReturnButton(): boolean {
    return this.enableCustomerReturnButton;
  }

  public showCommercialButton(): boolean {
    return this.enableCommercialReturnButton;
  }

  public goToStratificationDetailsEditMode(itemStorage: InvItemStorage) {
    // this.logger.debug(`edit() this.inventoryService.selectedInventoryRecord = ${JSON.stringify(this.inventoryService.selectedInventoryRecord)}`);
    // this.logger.debug(`edit() this.inventoryService.selectedInventoryItemLocation = ${JSON.stringify(this.inventoryService.selectedInventoryItemLocation)}`);
    this.stratificationDetailsSectionEditable = true;

    this.preEditInvItemStorage = [];
    this.editedInvItemStorage = [];

    for (let i = 0; i < this.inventoryService.selectedInventoryItemLocation.itemStorage.length; i++) {
      this.preEditInvItemStorage.push(new InvItemStorage(this.inventoryService.selectedInventoryItemLocation.itemStorage[i]));
      this.editedInvItemStorage.push(new InvItemStorage(this.inventoryService.selectedInventoryItemLocation.itemStorage[i]));
    }

    this.editInvItemS = itemStorage;
    // this.logger.debug(`this.preEditInvItemStorage = ${JSON.stringify(this.preEditInvItemStorage)}`);
    // this.logger.debug(`this.editedInvItemStorage = ${JSON.stringify(this.editedInvItemStorage)}`);
  }

  public cancelStratificationDetailsEdit() {
    // restore previous values
    this.inventoryService.selectedInventoryItemLocation.itemStorage = [];
    for (let i = 0; i < this.preEditInvItemStorage.length; i++) {
      const newInvItemStorage = new InvItemStorage(this.preEditInvItemStorage[i]);
      this.inventoryService.selectedInventoryItemLocation.itemStorage.push(newInvItemStorage);
    }

    this.editInvItemS = null;
    this.stratificationDetailsSectionEditable = false;
  }

  public clearInvItemStorage() {
    this.inventoryService.selectedInventoryItemLocation.itemStorage = [];
  }

  public removeInvItemStorage(itemToRemove: InvItemStorage) {
    this.editedInvItemStorage.splice(this.editedInvItemStorage.indexOf(itemToRemove), 1);
    // this.logger.debug(`this.editedInvItemStorage = ${JSON.stringify(this.editedInvItemStorage)}`);
  }

  public addStratificationDetails() {
    if (this.editedInvItemStorage === undefined) {
      this.clearInvItemStorage();
    }
    if (this.editedInvItemStorage.length === 0) {
      const newInvItemStorage = new InvItemStorage();
      // this.logger.debug(`push newInvItemStorage = ${JSON.stringify(newInvItemStorage)}`);
      this.editedInvItemStorage.push(newInvItemStorage);
    } else {
      const newInvItemStorage = new InvItemStorage();
      // this.logger.debug(`unshift newInvItemStorage = ${JSON.stringify(newInvItemStorage)}`);
      this.editedInvItemStorage.unshift(newInvItemStorage);
    }
    // this.logger.debug(`addStratificationDetails() - this.editedInvItemStorage = ${JSON.stringify(this.editedInvItemStorage)}`);
  }

  public saveStratificationDetailsSection() {
    if (this.isFormValid(this.stratificationDetailsForm)) {
      this.save();
      this.stratificationDetailsSectionEditable = false;
    }
  }

  public isInvItemStorageInfoValid(i: number): boolean {
    if (this.editedInvItemStorage[i].stratificationRef) {
      return true;
    } else {
      return false;
    }
  }

  public save() {

    for (let i = 0; i < this.editedInvItemStorage.length; i++) {
      if (this.editedInvItemStorage[i].itemStorageIdentifier === null || this.editedInvItemStorage[i].itemStorageIdentifier === '') {

        // this should theoretically never happen since we don't allow the user to Add
        this.logger.error(`this.editedInvItemStorage[i].itemStorageId === null or empty string`);

      } else { // the edited item location has a itemLocationId

        // make sure all the info need to build the location ref has been provided
        if (this.isInvItemStorageInfoValid(i)) {

          // this.logger.debug(`edit = isInvItemStorageInfoValid() returns true`);
          // this.logger.debug(`save() else - this.preEditInvItemStorage[i] = ${JSON.stringify(this.preEditInvItemStorage[i])}`);
          // this.logger.debug(`save() else - this.editedInvItemStorage[i] = ${JSON.stringify(this.editedInvItemStorage[i])}`);

          const editedExpirationDateString = (this.editedInvItemStorage[i].expirationDate) ? this.editedInvItemStorage[i].expirationDate.toDateString() : '';
          const preEditExpirationDateString = (this.preEditInvItemStorage[i].expirationDate) ? this.preEditInvItemStorage[i].expirationDate.toDateString() : '';
          const editedManufacturerDateString = (this.editedInvItemStorage[i].manufacturerDate) ? this.editedInvItemStorage[i].manufacturerDate.toDateString() : '';
          const preEditManufacturerDateString = (this.preEditInvItemStorage[i].manufacturerDate) ? this.preEditInvItemStorage[i].manufacturerDate.toDateString() : '';

          if (this.editedInvItemStorage[i].lotNumber === this.preEditInvItemStorage[i].lotNumber &&
            editedExpirationDateString === preEditExpirationDateString &&
            editedManufacturerDateString === preEditManufacturerDateString) {

            // no changes to the editable lot info associated with this itemStorage - so no need to do update

          } else {

            // this.logger.debug(`update - this.editedInvItemStorage[i].lotNumber = ${this.editedInvItemStorage[i].lotNumber}`);

            // if the user blanks out the lot number than set expiration date and manufactured date to null also
            if (this.editedInvItemStorage[i].lotNumber === null || this.editedInvItemStorage[i].lotNumber === '') {
              this.editedInvItemStorage[i].expirationDate = null;
              this.editedInvItemStorage[i].manufacturerDate = null;
            }

            // update the edited item storage element contained within this inventory location contained within this Inventory Record
            this.inventoryService.updateItemStorage(
              this.inventoryService.selectedInventoryRecord.id,
              this.inventoryService.selectedInventoryItemLocation.itemLocationIdentifier,
              this.editedInvItemStorage[i]).then(result => {

              // this.logger.debug(`result = ${JSON.stringify(result)}`);
              this.notificationService.successMsg('The Inventory Item Storage has been updated');
              this.refreshSelectedInventoryRecord();

            }, error => {
              this.logger.error(`Error updating Inventory Item Storage: ${error}`);
            });
          }
        } else {
          // this.logger.debug(`need to fill out form info completely`);
        }
      }
    }
  }

  public iconChange() {
    this.collapseStratificationDetails = !this.collapseStratificationDetails;
  }

  public stratificationDetailsFormIsValid() {
    return true;
  }

  public verifyStratificationDetailsForm() {
    return true;
  }

  public isValidDate(date: any) {
    return date && Object.prototype.toString.call(date) === '[object Date]' && !isNaN(date);
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  private getSelectedLotNumber(selectedLotNumber: string): string {
    if (selectedLotNumber === 'none') {
      return null;
    } else {
      return selectedLotNumber;
    }
  }

  public isEditingThisRow(record: InvItemStorage): boolean {
    return this.editInvItemS && this.editInvItemS.itemStorageIdentifier === record.itemStorageIdentifier;
  }

  public isEditingAnyRow(): boolean {
    return this.editInvItemS !== null;
  }

  public dataDisplayUpdated(data) {
    this.inventoryService.selectedInventoryItemLocation.itemStorage = data;
  }

  public saveInvItemStorage(invItemStorage: InvItemStorage) {
    this.loadingInvItems = true;
    this.inventoryService.updateItemStorage(this.inventoryService.selectedInventoryRecord.id,
      this.inventoryService.selectedInventoryItemLocation.itemLocationIdentifier,
      invItemStorage).then(result => {
      this.notificationService.successMsg(`The Inventory Item Storage has been updated`);
      this.editInvItemS = null;
      this.stratificationDetailsSectionEditable = false;
      this.loadingInvItems = false;
    }, error => {
      this.logger.error(`Error updating Inventory Item Storage: ${error}`);
    });
  }

  public saveClicked(invItemStorage: InvItemStorage) {
    this.saveInvItemStorage(invItemStorage);
  }

  public deleteInvItemStorage(invItemStorage: InvItemStorage) {
    this.loadingInvItems = true;
    this.inventoryApiService.deleteItemStorage(this.inventoryService.selectedInventoryRecord.id,
      this.inventoryService.selectedInventoryItemLocation.itemLocationIdentifier, invItemStorage.itemStorageIdentifier)
      .pipe(takeUntil(this.destroy$))
      .subscribe(invRecord => {
        this.notificationService.successMsg('The Inventory Item Storage has been deleted.');
        // this.inventoryService.setSelectedInventoryRecord(invRecord);;
        this.refreshInvItemLocation(invRecord);
        // this.refreshSelectedInventoryRecord();
        this.loadingInvItems = false;
      });

  }

  private refreshInvItemLocation(invRec: InvRecord) {
    for (let i: number = 0; i < invRec.itemLocations.length; i++) {
      if (invRec.itemLocations[i].locationRef.name === this.inventoryService.selectedInventoryItemLocation.locationRef.name) {
        this.inventoryService.setSelectedInventoryItemLocation(invRec.itemLocations[i]);
      }
    }
    this.getInvItemStorageDetails();
  }

  public getInvItemStorageDetails() {
    if (this.invItemStorageWrapper) {
      this.invItemStorageWrapper.populateDataList(this.inventoryService.selectedInventoryItemLocation.itemStorage);
    }
  }

  public isLocked(): boolean {
    return this.inventoryService.selectedInventoryItemLocation.isLocked;
  }
  public demandPlanningDataDisplayUpdated(data: InvDemand[]): void {
    this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryDemand = data;
  }

  public pipelineDataDisplayUpdated(data): void {
    this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryPipeline = data;
  }

  public getDemandHistoryDetails() {
    if (!this.utilService.isNullOrUndefined(this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryDemand)) {
      this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryDemand.forEach(demand => {
        const newDemandDate = new Date(demand.demandDate);
        demand.demandDateStr = (newDemandDate.getMonth() + 1) + '/' + newDemandDate.getFullYear();
      });
    }
    if (this.demandPlanningTableWrapper) {
      this.demandPlanningTableWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryDemand);
    }
  }

  public isEditingDemandHistoryRow(record: InvDemand): boolean {
    return this.editDemandHistory === record;
  }

  public isEditingAnyDemandHistoryRow(): boolean {
    return this.editDemandHistory !== null;
  }

  public isEditingPipelineInformationRow(record: InvPipeline): boolean {
    return this.editPipelineInfo === record;
  }

  public isEditingAnyPipelineInformationRow(): boolean {
    return this.editPipelineInfo !== null;
  }

  public editClickedForDemandHistory(invDemand: InvDemand) {
    this.preEditingDemandHistory = [];
    for (let i: number = 0; i < this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryDemand.length; i++) {
      this.preEditingDemandHistory.push(new InvDemand(this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryDemand[i]));
    }
    this.editDemandHistory = invDemand;
    this.isDemandHistoryInformationEditable = true;
  }

  public cancelClickedForDemandHistory() {
    this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryDemand = [];
    for (let i: number = 0; i < this.preEditingDemandHistory.length; i++) {
      const demandHistory = new InvDemand(this.preEditingDemandHistory[i]);
      this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryDemand.push(demandHistory);
    }
    if (this.demandPlanningTableWrapper) {
      this.demandPlanningTableWrapper.populateDataList(this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryDemand);
    }
    this.editDemandHistory = null;
    this.isDemandHistoryInformationEditable = false;
  }

  public editClickedForPipelineInfo(invPipeline: InvPipeline) {
    this.preEditingPipelineInfo = [];
    for (let i: number = 0; i < this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryPipeline.length; i++) {
      this.preEditingPipelineInfo.push(new InvPipeline(this.inventoryService.selectedInventoryRecord.inventoryPlanning.inventoryPipeline[i]));
    }
    this.editPipelineInfo = invPipeline;
    this.isPipelineInformationEditable = true;
  }

  public saveDemandHistory() {
   /* this.savingDemandHistoryInfo = true;
    this.inventoryService.saveDemandPlanningInfo(this.inventoryService.selectedInventoryRecord).then((result: InvRecord) => {
      this.notificationService.successMsg(`Demand History has been saved`);
      this.editDemandHistory = null;
      this.isDemandHistoryInformationEditable = false;
      this.savingDemandHistoryInfo = false;
      this.refreshInvItemLocation(result);
      this.getDemandHistoryDetails();
    });*/
  }

  public onHeaderButtonClicked(actionId: string): void {
    if (actionId === 'Create New') {
      this.addNewPipelineInfo();
    }
  }

  public addingNewPipelineInfo(): boolean {
    return !this.isAddingNewPipelineInfo;
  }

  public cancelNewPipelineInfo() {
    this.editPipelineInfo = null;
    this.isAddingNewPipelineInfo = false;
  }

  public addNewPipelineInfo() {
    this.editPipelineInfo = new InvPipeline();
    this.isAddingNewPipelineInfo = true;
  }

  public onPageChanged(index: number): void {
    // this.currentPage = index;

    const selectedInventoryItem = this.inventoryService.selectedInventoryItems[index];
    this.inventoryService.getInventoryRecordById(selectedInventoryItem.id).then(result => {
      this.inventoryService.selectedInventoryRecord = result;
    }, error => {
      this.logger.error(`getInventoryRecordById() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Inventory Record');
    });
  }

  public trackItemStorage(index: number, invItemStorage: InvItemStorage) {
    return invItemStorage.itemStorageIdentifier;
  }

  public onCheckboxChange(selected: boolean, item: InvItemStorage[], index: number): void {
    this.inventoryService.selectedInventoryItemLocation.itemStorage.forEach(val => {
      if (val.itemStorageIdentifier === item[index].itemStorageIdentifier) {
        this.setStratifications(item, index);
          val.selected = true;
        this.showRecordDetails = true;
      } else {
        val.selected = false;
      }
    });
    this.inventoryService.selectedInventoryItemLocation.itemStorage[index] = item[index];
  }

  public setStratifications(item: InvItemStorage[], index: number): void {

        this.selectedstratificationRefTo = item[index].stratificationRef;
        this.selectedstratificationRefFrom = item[index].stratificationRef;
        this.initializeQuantities();
        this.determineLotNumbers(this.selectedstratificationRefFrom.name);

  }

}
