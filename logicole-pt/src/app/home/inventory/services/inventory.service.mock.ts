import {InvDestructionMethod} from '../models/inv-destruction-method.model';
import {InvGainType} from '../models/inv-gain-type.model';
import {InvLossType} from '../models/inv-loss-type.model';
import {InvStratificationRef} from '../models/inv-stratification-ref.model';
import {InvLocationTypeRef} from '../models/inv-location-type-ref.model';
import {InvRecord} from '../models/inv-record.model';
import {InventorySystem} from '../models/inv-system.model';
import {InvItemLocation} from '../models/inv-item-location.model';
import {Observable, of} from 'rxjs';
import {InvItemStorage} from '../models/inv-item-storage.model';
import {InventoryStorageLocationRef} from '../models/inventory-storage-location-ref.model';
import {InventoryStorageLocation} from '../models/inventory-storage-location.model';
import {InventorySystemRef} from '../models/inv-system-ref.model';
import {Catalog} from '../../catalog/models/catalog.model';

export class InventoryServiceMock {

  public destructionMethods: InvDestructionMethod[] = [];
  public gainTypes: InvGainType[] = [];
  public lossTypes: InvLossType[] = [];
  public stratificationRefs: InvStratificationRef[] = [];


  public locationTypeRefs: InvLocationTypeRef[] = [];
  public locationTypeNames: string[] = [];

  private currentSearchInput: string = '';
  private currentSearchOrgId: string = '';
  public currentInventorySearchResults: InvRecord[] = [];
  public allInventorySearchOwners: string[] = [];

  public currentLocationManagementTreeData: Array<any> = [];

  public currentInventoryOwners: InventorySystem[] = [];

  public storageAreasAssociatedWithSelectedOwner: InventoryStorageLocation[] = [];
  public storageAreaNamesAssociatedWithSelectedOwner: string[] = [];
  public updatedDefaultStorageAreaRef: InventoryStorageLocationRef = new InventoryStorageLocationRef();

  public locationsAssociatedWithSelectedOwner: InventoryStorageLocation[] = [];
  public locationNamesAssociatedWithSelectedOwner: string[] = [];
  public updatedDefaultLocationRef: InventoryStorageLocationRef = new InventoryStorageLocationRef();
  public attemptedToRetrieveLocationNames: boolean = false;
  public showInventoryOwnerDetailsBackButton: boolean = false;

  public selectedInventoryRecord: InvRecord = new InvRecord();
  public selectedInventoryRecords: InvRecord[] = [];
  public selectedInventoryRecordLevelQuantity: number = 0;


  public storageAreaAssociatedWithSelectedLocation: InventoryStorageLocation = new InventoryStorageLocation();
  public inventoryRecordsAtSelectedLocation: InvRecord[];
  public selectedInventoryItemLocation: InvItemLocation = new InvItemLocation();

  public recommendedLevelChanges: InvRecord[] = [];




  public addNewItemLocation(inventoryRecordId: string,
                            itemLoc: InvItemLocation) {
    return of(new InvRecord());
  }

  public createItemStorage(inventoryRecordId: string, itemLocationId: string, itemStorage: InvItemStorage) {
    return of(new InvRecord());
  }

  public deleteItemStorage(inventoryRecordId: string, itemLocationId: string, itemStorageId: string) {
    return of(new InvRecord());
  }

  public doInventorySearch() {
    return true;
  }


  public getCurrentInventorySearchResults(): Observable<InvRecord[]> {
    return of([new InvRecord()]);
  }

  public getCurrentInventoryOwnerSearchResults(): Observable<string[]> {
    return of(['']);
  }

  public getCurrentSearchInput(): string {
    return '';
  }

  public getCurrentSearchOrgId(): string {
    return '';
  }


    public getStratificationStates() {
    return [];
  }

  public getInventoryRecordAtSelectedLocation(): Observable<InvRecord[]> {
    return of([new InvRecord()]);
  }

  public getInventoryRecordById(inventoryRecordId: string) {
    return [];
  }

  public getInventoryRecordsByLocation(locationId: string) {
    return [];
  }

  public getInventoryRecordsByOrgId(orgId: string) {
    return [];
  }

  public getInventoryRecordsByProduct(enterpriseProductIdentifier: string) {
    return [];
  }

  public createInventoryRecord(customerItemSourcing: Catalog) {
    return of();
  }

  public getSelectedInventoryItemLocation(): InvItemLocation {
    const invItemLocation = new InvItemLocation();
    invItemLocation.locationRef = new InventoryStorageLocationRef();
    invItemLocation.locationRef.locationTypeRef = new InvLocationTypeRef();
    invItemLocation.itemStorage = [];

    return invItemLocation;
  }

  public getSelectedInventoryRecord(): InvRecord {
    const invRec = new InvRecord();
    invRec.inventorySystemRef = new InventorySystemRef();
    return invRec;
  }

  public getSelectedInventoryRecords(): Observable<InvRecord[]> {
    return of([new InvRecord()]);
  }


  public getStratificationCounts(inventoryRecordId: string, itemLocationId: string, condition: string) {
    return 0;
  }


  public retrieveStratificationStates() {
  }


  public removeItemLocation(inventoryRecordId: string,
                            itemLocationId: string) {
    return of(new InvRecord());
  }

  public saveInventoryRecordInfo(record: InvRecord) {
    return of(new InvRecord());
  }

  public saveItemLocationInfo(inventoryRecordId: string,
                              itemLocation: InvItemLocation) {
    return of(new InvRecord());
  }

  public setCurrentInventorySearchResults(searchResults: InvRecord[]) {
  }

  public setCurrentSearchInput(value: string) {
  }

  public setCurrentSearchOrgId(value: string) {
  }

  public setInventoryRecordsAtSelectedLocation(value: InvRecord[]) {
  }

  public setItemLocationToPrimary(inventoryRecordId: string, itemLocationId: string) {
    return of(new InvRecord());
  }

  public setSelectedInventoryItemLocation(value: InvItemLocation) {
  }

  public setSelectedInventoryRecord(value: InvRecord) {
  }

  public setSelectedInventoryRecords(value: InvRecord[]) {
  }

  public updateItemStorage(inventoryRecordId: string, itemLocationId: string, itemStorage: InvItemStorage) {
    return of(new InvRecord());
  }

  public getExportableData(): void {
    return;
  }

  public getInventorySystemParent(inventorySystemId: string): Observable<InventorySystemRef> {
    return of(new InventorySystemRef());
  }

  public getMaxUploadSize(): Observable<number> {
    return of(100);
  }

}
