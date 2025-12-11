import {Injectable} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {InventoryApiService} from './inventory-api.service';
import {InvRecord} from '../models/inv-record.model';
import {InvItemLocation} from '../models/inv-item-location.model';
import {InventorySystem} from '../models/inv-system.model';
import {InvStratificationRef} from '../models/inv-stratification-ref.model';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../services/util.service';
import {InvItemStorage} from '../models/inv-item-storage.model';
import {BehaviorSubject, Observable} from 'rxjs';
import {InventoryStorageLocation} from '../models/inventory-storage-location.model';
import {EStockOwnership} from '../models/e-stock-ownership';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';
import {RouteConstants} from '@lc-constants/*';
import {InvPlanning} from '../models/inv-planning.model';
import {Attachment} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {LocationApiService} from './location-api.service';
import {PickList} from '../../fulfillment/models/pick-list.model';

@Injectable({
  providedIn: 'root'
})
export class InventoryService {

  public readonly ACTIVE: string = 'ACTIVE';
  public readonly INACTIVE: string = 'INACTIVE';
  public readonly ALL: string = 'ALL';
  public statusSelection: string;
  public stratificationRefs: InvStratificationRef[] = [];
  public collapsedLocationFlags: Array<boolean> = [];

  private currentSearchInput: string = '';
  private currentSearchOrgId: string = '';
  public currentInventorySearchResults: InvRecord[] = [];

  public inventorySystems: InventorySystem[] = [];
  // This is to populate the dropdown on the fulfillment pages
  public selectedInventorySystemId: string;

  public selectedInventoryRecord: InvRecord = new InvRecord();
  public selectedInventorySystem: InventorySystem = new InventorySystem();
  public selectedInvRecord: InvRecord = new InvRecord();
  public pagedItemIds: string[] = [];
  public selectedInventoryRecords: InvRecord[] = [];

  // public storageLocationCopy: InventoryStorageLocation;
  public inventoryRecordsAtSelectedLocation: InvRecord[];
  public selectedInventoryItemLocation: InvItemLocation = new InvItemLocation();
  public selectedInventoryItems: InvRecord[] = [];

  public selectedPicklist: PickList = new PickList();
  public refreshPicklistDataRequired$ = new BehaviorSubject<boolean>(false);


  public recommendedLevelChanges: InvRecord[] = [];

  public refreshInventoryRecordsSearchDataRequired$ = new BehaviorSubject<boolean>(false);

  public invRecInformationSectionEditable: boolean = false;
  public invRecItemLocationSectionEditable: boolean = false;
  public invRecDemandPlanningInformationSectionEditable: boolean = false;

  public canHidePlanningInfo: boolean = false;
  public canHidePlanningInfoAtRecord: boolean = false;
  public canSortFilterForPlanning: boolean = false;
  public canHidePackingInfo: boolean = false;
  public canSortFilterForPacking: boolean = false;

  public planningConfigurationOption: string = '';
  public isItemPlanningConfiguration: boolean;
  public isLocationPlanningConfiguration: boolean;
  public planningRecords: InvPlanning[] = [];
  public hasReorderOrLevel: boolean = false;


  // TODO use currentInventorySearchResults, a lot of common collections here, are all needed?
  public recordsFound: InvRecord[] = [];

  public recordSearchString: string;

  public findSubmitted: boolean;

  public searchStringRequired: boolean;

  constructor(private logger: LoggerService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private locationApiService: LocationApiService,
              private inventoryApiService: InventoryApiService) {

    this.logger.debug(`starting inventoryService`);
    // retrieve static data used in dropdowns - saved so we don't need to retrieve more than once
  }


  public addNewItemLocation(inventoryRecordId: string,
                            itemLoc: InvItemLocation) {
    return this.inventoryApiService.addNewItemLocation(inventoryRecordId, itemLoc);
  }



  public setInventoryRecordStatus() {
    const activeStatus = !(this.selectedInventoryRecord.recordStatus === this.ACTIVE);
    return this.inventoryApiService.setInventoryRecordStatus(activeStatus, this.selectedInventoryRecord);
  }

  public processInventorySearchResults(result: InvRecord[]) {
    this.currentInventorySearchResults = result;
    // set up display/export strings
    for (let i = 0; i < this.currentInventorySearchResults.length; i++) {
      // TODO remove once this data exists
      this.currentInventorySearchResults[i].dueInQuantity = 0;
      this.currentInventorySearchResults[i].dueOutQuantity = 0;
    }
  }

  public goToInventoryDetails(itemId: string, reload?: boolean) {
    // this.navigationService.navigateToStateWithDataParameters(RouteConstants.INVENTORY_REC_ACCOUNTABILITY_DETAILS, {id: itemId});
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.INVENTORY_REC_ACCOUNTABILITY_DETAILS, {id: 'multi'});
  }

  public goToLocationDetails(itemId: string, reload?: boolean) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.INVENTORY_REC_LOC_ACCOUNTABILITY_DETAILS, {id: 'multi'});
  }

  public doInventorySearch() {
    return this.inventoryApiService.getInventoryRecordsByOrgId(this.currentSearchOrgId).toPromise().then(result => {
      this.processInventorySearchResults(result);

      return true;
    }, (error) => {
      this.currentInventorySearchResults = [];
      this.logger.error(`doInventorySearch() failed - this.currentInventorySearchResults = ${JSON.stringify(this.currentInventorySearchResults)}`);
      return false;
    });
  }

  public getCurrentInventorySearchResults(): InvRecord[] {
    return this.currentInventorySearchResults;
  }


  public getCurrentSearchInput(): string {
    return this.currentSearchInput;
  }

  public getCurrentSearchOrgId(): string {
    return this.currentSearchOrgId;
  }

  public getStratificationStates() {
    if (this.stratificationRefs.length === 0) {
      return this.inventoryApiService.getStratificationStates().toPromise().then(result => {
        this.stratificationRefs = result;
        return this.stratificationRefs;
      }, (error) => {
        this.notificationService.errorMsg('There was a problem retrieving the inventory stratification states.',
          'Error Message', {positionClass: 'toast-top-center'});
        return [];
      });
    } else {
      return Promise.resolve(this.stratificationRefs);
    }
  }


  public getInvRecordList(itemSelections?: InvRecord[]): Observable<InvRecord[]> {
    const selections = itemSelections ? itemSelections : this.selectedInventoryItems;
    return this.inventoryApiService.getInvRecordList(selections);
  }

  public getInventoryRecordAtSelectedLocation(): InvRecord[] {
    return this.inventoryRecordsAtSelectedLocation;
  }

  public getInventoryRecordById(inventoryRecordId: string) {
    return this.inventoryApiService.getInventoryRecordById(inventoryRecordId).toPromise().then(result => {
      this.logger.debug(`getInventoryRecordById() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      this.notificationService.errorMsg('There was a problem retrieving the inventory record.',
        'Error Message', {positionClass: 'toast-top-center'});
      return [];
    });
  }

  public getInventoryRecordsByLocation(locationId: string) {
    return this.inventoryApiService.getInventoryRecordsByLocation(locationId);
  }

  public getInventoryRecordsByOrgId(orgId: string) {
    return this.inventoryApiService.getInventoryRecordsByOrgId(orgId).toPromise().then(result => {
      return result;
    }, (error) => {
      this.notificationService.errorMsg('There was a problem retrieving the inventory records.',
        'Error Message', {positionClass: 'toast-top-center'});
      return [];
    });
  }

  public getInventoryRecordsByProduct(enterpriseProductIdentifier: string) {
    return this.inventoryApiService.getInventoryRecordsByProduct(enterpriseProductIdentifier).toPromise().then(result => {
      return result;
    }, (error) => {
      this.notificationService.errorMsg('There was a problem retrieving the inventory records by product.',
        'Error Message', {positionClass: 'toast-top-center'});
      return [];
    });
  }

  public createInventoryRecord(customerItemSourcingId: string) {
    return this.inventoryApiService.createInventoryRecord(customerItemSourcingId);

  }


  public getSelectedInventoryItemLocation(): InvItemLocation {
    // this.logger.debug(`get this.selectedInventoryItemLocation = ${JSON.stringify(this.selectedInventoryItemLocation)}`);
    return this.selectedInventoryItemLocation;
  }

  public getSelectedInventoryRecord(): InvRecord {
    return this.selectedInventoryRecord;
  }

  public getStratificationCounts(inventoryRecordId: string, itemLocationId: string, condition: string) {
    return this.inventoryApiService.getStratificationCounts(inventoryRecordId, itemLocationId, condition).toPromise().then(result => {
      return result;
    }, (error) => {
      this.notificationService.errorMsg('There was a problem retrieving the stratification count.',
        'Error Message', {positionClass: 'toast-top-center'});
      return 0;
    });
  }

  public retrieveStratificationStates() {
    this.inventoryApiService.getStratificationStates().toPromise().then(result => {
      this.stratificationRefs = result;
    }, (error) => {
      this.stratificationRefs = [];
    });
  }

  public goToViewLocationDetails(inventoryItemLocation: InvItemLocation, index): void {
    this.setSelectedInventoryItemLocation(inventoryItemLocation);
    for (let i = 0; i < this.selectedInventoryRecord.itemLocations.length; i++) {
/*      if (i === index) {
        this.collapsedLocationFlags[i] = true;
      } else {
        this.collapsedLocationFlags[i] = false;
      }*/
    }
  }


  public removeItemLocation(inventoryRecordId: string,
                            itemLocationId: string) {
    return this.inventoryApiService.removeItemLocation(inventoryRecordId, itemLocationId);
  }

  public saveInventoryRecordInfo(record: InvRecord) {
    return this.inventoryApiService.saveInventoryRecordInfo(record);

  }

  public saveItemLocationInfo(inventoryRecordId: string,
                              itemLocation: InvItemLocation) {
    return this.inventoryApiService.saveItemLocationInfo(inventoryRecordId, itemLocation);
  }

  public setCurrentSearchInput(value: string) {
    this.currentSearchInput = value;
  }

  public setCurrentSearchOrgId(value: string) {
    this.currentSearchOrgId = value;
  }

  public setInventoryRecordsAtSelectedLocation(value: InvRecord[]) {
    this.inventoryRecordsAtSelectedLocation = value;
  }

  public setItemLocationToPrimary(inventoryRecordId: string, itemLocationId: string) {
    return this.inventoryApiService.setItemLocationToPrimary(inventoryRecordId, itemLocationId).toPromise().then(result => {
      this.logger.debug(`setItemLocationToPrimary() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      this.logger.debug(`setItemLocationToPrimary() error = ${JSON.stringify(error)}`);
      return new InvRecord();
    });
  }

  public setSelectedInventoryItemLocation(value: InvItemLocation) {
    this.selectedInventoryItemLocation = value;
    // this.logger.debug(`set this.selectedInventoryItemLocation = ${JSON.stringify(this.selectedInventoryItemLocation)}`);
  }

  public setSelectedInventoryRecord(value: InvRecord) {
    this.selectedInventoryRecord = value;
  }

  public updateItemStorage(inventoryRecordId: string, itemLocationId: string, itemStorage: InvItemStorage) {
    return this.inventoryApiService.updateItemStorage(inventoryRecordId, itemLocationId, itemStorage).toPromise().then(result => {
      this.logger.debug(`updateItemStorage() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      this.logger.debug(`updateItemStorage() error = ${JSON.stringify(error)}`);
      return new InvRecord();
    });
  }


  public findInventoryRecords(setCurrent?: boolean) {
    this.recordsFound = new Array<InvRecord>();
    this.searchStringRequired = false;

    if (null == this.recordSearchString || this.recordSearchString.length < 3) {
      this.notificationService.errorMsg('At least 3 characters is needed to find an inventory record.', 'Find an inventory record error');
      this.searchStringRequired = true;
    } else {
      const itemStatus = this.statusSelection;
      this.inventoryApiService.findInventoryRecords(this.recordSearchString, itemStatus).subscribe((data) => {
        this.findSubmitted = true;
        // TODO these don't need to be different collections
        if (setCurrent) {
          this.currentInventorySearchResults = data;
        } else {
          this.recordsFound = data;
        }
      }, error => {
        this.logger.error(`Error finding inventory records: ${JSON.stringify(error)}`);
      });
    }
  }

  public canPlanningBeHidden(value: string) {
    if (value === 'Item') {
      this.canHidePlanningInfo = true;
      this.canSortFilterForPlanning = false;
      this.canHidePlanningInfoAtRecord = false;
    } else if (value === 'Location') {
      this.canHidePlanningInfo = false;
      this.canSortFilterForPlanning = true;
      this.canHidePlanningInfoAtRecord = true;
    } else {
      this.canHidePlanningInfo = false;
      this.canSortFilterForPlanning = true;
      this.canHidePlanningInfoAtRecord = false;
    }
  }

  public canPackingBeHidden(value: string) {
    if (value === 'Item' || value === 'Location') {
      this.canHidePackingInfo = true;
      this.canSortFilterForPacking = false;
    } else {
      this.canHidePackingInfo = false;
      this.canSortFilterForPacking = true;
    }
  }


   public getInventoryRecordSearchResultsAndAggregations(searchText: string, nodeId: string, searchCriteria: SearchCriterion[], itemStatus: string) {
     const searchInput = new SearchInput();
     searchInput.searchText = searchText;
     searchInput.searchCriteria = searchCriteria;
     return this.inventoryApiService.getInventoryRecordsSearchResults(itemStatus, nodeId, searchInput);
   }

  public setPlanningConfigurationOption(value: string) {
   this.planningConfigurationOption = value;
   if (this.planningConfigurationOption === 'Location') {
     this.isLocationPlanningConfiguration = true;
     this.isItemPlanningConfiguration = false;
   }
   if (this.planningConfigurationOption === 'Item') {
     this.isItemPlanningConfiguration = true;
     this.isLocationPlanningConfiguration = false;
   }
}
  public getPlanningConfigurationOption(): string {
    return this.planningConfigurationOption;
  }
  public getInvRecordById(id): Observable<InvRecord> {
    return this.inventoryApiService.getInvRecordById(id);
  }

   public setPlanningForItemLocations(invRecId: string, invItemLocationIdentifier: string): InvPlanning {
     let updatedPlanning: InvPlanning;
     for (const planning of this.planningRecords) {
       if (planning.inventoryRecordRef.id === invRecId && planning.itemLocationIdentifiersList.includes(invItemLocationIdentifier)) {
         updatedPlanning = planning;
         break;
       }
     }

     return updatedPlanning;
   }

   public setPlanningForRecords(invRecId: string): InvPlanning {
    let planningInfo: InvPlanning;
    for (const planningRec of this.planningRecords) {
       if (planningRec.inventoryRecordRef.id === invRecId) {
         planningInfo = planningRec;
         break;
       }
     }
    return planningInfo;
   }

   public setReorderLevelBool(value: boolean) {
    this.hasReorderOrLevel = value;
   }

  public saveAttachment(attachment: Attachment): Observable<Attachment> {
    return this.inventoryApiService.saveAttachment(this.selectedInventoryRecord.id, attachment);
  }

  public removeAttachment(fileId: string): Observable<InvRecord> {
    return this.inventoryApiService.removeAttachment(this.selectedInventoryRecord.id, fileId);
  }

  public getMaxUploadSize(): Observable<number> {
    return this.inventoryApiService.getMaxUploadSize();
  }

  public setPicklist(value: PickList) {
    this.selectedPicklist = value;
  }


}
