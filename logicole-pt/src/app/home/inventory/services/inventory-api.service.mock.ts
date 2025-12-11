import {Observable, of} from 'rxjs';
import {InvItemStorage} from '../models/inv-item-storage.model';
import {InvRecord} from '../models/inv-record.model';
import {InventorySystem} from '../models/inv-system.model';
import {InvAccountabilityRecord} from '../models/inv-accountability-record.model';
import {InvAudit} from '../inv-audit/models/inv-audit.model';
import {InvGainType} from '../models/inv-gain-type.model';
import {InvLocationTypeRef} from '../models/inv-location-type-ref.model';
import {InventoryStorageLocation} from '../models/inventory-storage-location.model';
import {LcNodeTree, Note} from '@lc-app-models';
import {InvItemLocation} from '../models/inv-item-location.model';
import {InvPipeline} from '../models/inv-pipeline.model';

export class InventoryApiServiceMock {

  public addNewItemLocation(inventoryRecordId: string,
                            itemLoc: InvItemLocation): Observable<InvRecord> {
    return of();
  }

  public beginInventoryFromLocationManagement(invAudit: InvAudit) {
    return of();
  }

  public calculateLevelQuantity(inventoryRecordId: string, calculateForLog: boolean): Observable<number> {
    return of();
  }

  public calculateReorderQuantity(inventoryRecordId: string, calculateForLog: boolean): Observable<number> {
    return of();
  }

  public computeAverageLeadTime(inventoryRecordId: string): Observable<number> {
    return of();
  }

  public computeDailyDemandRate(inventoryRecordId: string): Observable<number> {
    return of();
  }

  public createItemStorage(inventoryRecordId: string, itemLocationId: string, itemStorage: InvItemStorage): Observable<InvRecord> {
    return of();
  }

  public deleteItemStorage(inventoryRecordId: string, itemLocationId: String, itemStorageId: string): Observable<InvRecord> {
    return of();
  }

  public getAccountabilityLogsByItemLocationId(itemLocationId: string) {
    return of();
  }

  public getAllInventoryRecords() {
    return of();
  }

  public getDestructionMethods() {
    return of();
  }

  public getGainTypes() {
    return of([new InvGainType()]);
  }

  public getInventoryLocationById(inventoryLocationId: string) {
    return of();
  }

  public getInventoryLocations() {
    return of();
  }

  public getInventoryLocationsByStorageId(storageAreaId: string) {
    return of();
  }

  public getInventoryOwnerById(inventoryOwnerId: string) {
    return of();
  }

  public getInventoryOwners() {
    return of(new Array<InventorySystem>());
  }

  public getInventorySystemById(inventorySystemId: string): Observable<InventorySystem> {
    return of(new InventorySystem());
  }

  public getInventorySystems() {
    return of(new Array<InventorySystem>());
  }

  public getInventorySystemsByStatus(status: string) {
    return of(new Array<InventorySystem>());
  }

  public getInventoryRecordById(inventoryRecordId: string) {
    return of(new InvRecord());
  }

  public getInventoryRecordsByLocation(locationId: string) {
    return of();
  }

  public getInventoryRecordsByOrgId(orgId: string) {
    return of();
  }

  public getInventoryRecordsByProduct(enterpriseProductIdentifier: string) {
    return of();
  }

  public getInventorySystemsStorageLocationTrees(): Observable<Array<LcNodeTree<InventoryStorageLocation>>> {
    return of();
  }

  public getInventoryOwnersTree() {
    return of();
  }

  public getInventoryTreeByOwnerId(inventoryOwnerId: string) {
    return of();
  }

  public getLossTypes() {
    return of();
  }

  public getStorageAreaById(storageAreaId: string) {
    return of();
  }

  public getStorageAreas() {
    return of();
  }

  public getStorageAreasByOrgId(orgId: string) {
    return of();
  }


  public getStratificationCounts(inventoryRecordId: string, itemLocationId: string, condition: string) {
    return of();
  }

  public getStratificationStates() {
    return of();
  }

  public lockLocation(locationId: string) {
    return of();
  }

  public lockStorageArea(storageAreaId: string) {
    return of();
  }

  public recordCommercialReturn(accountabilityRecord: InvAccountabilityRecord) {
    return of();
  }


  public removeItemLocation(inventoryRecordId: string,
                            itemLocationId: string): Observable<InvRecord> {
    return of();
  }

  public saveInventoryRecordInfo(record: InvRecord) {
    return of();
  }

  public saveItemLocationInfo(inventoryRecordId: string,
                              itemLocation: InvItemLocation): Observable<InvRecord> {
    return of();
  }

  public saveInventoryRecordNote(inventoryRecordId: string, note: Note): Observable<InvRecord> {
    return of();
  }

  public removeInventoryRecordNote(inventoryRecordId: string, noteId: string): Observable<InvRecord> {
    return of();
  }

  public setItemLocationToPrimary(inventoryRecordId: string, itemLocationId: string): Observable<InvRecord> {
    return of();
  }

  public transferQuantity(accountabilityRecord: InvAccountabilityRecord) {
    return of();
  }

  public unlockLocation(locationId: string) {
    return of();
  }

  public unlockStorageArea(storageAreaId: string) {
    return of();
  }

  public createInventoryOwner(invOwner: InventorySystem) {
    return of();
  }

  public updateInventoryOwner(invOwner: InventorySystem) {
    return of();
  }

  public updateInventoryOwnerContact(invOwner: InventorySystem) {
    return of();
  }

  public updateItemStorage(inventoryRecordId: string, itemLocationId: String, itemStorage: InvItemStorage): Observable<InvRecord> {
    return of();
  }

  public getLocationTypes() {
    const invLocationTypeRef = new InvLocationTypeRef();
    return of(new Array(invLocationTypeRef));
  }

  public getStorageLocationsByParentId(parentId: string) {
    return of();
  }

  public getLocationTypeRefs() {
    return of();
  }

  public getItemById() {
    return of();
  }

  public getMaxUploadSize(): Observable<number> {
    return of(100);
  }



}
