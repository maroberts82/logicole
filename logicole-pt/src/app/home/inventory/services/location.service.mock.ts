import {Observable, of} from 'rxjs';
import {InventoryStorageLocation} from '../models/inventory-storage-location.model';
import {InventorySystem} from '../models/inv-system.model';
import {InventorySystemRef} from '../models/inv-system-ref.model';
import {OrganizationRef} from '@lc-app-models';


export class LocationServiceMock {


  public selectedStorageLocation: InventoryStorageLocation = new InventoryStorageLocation();
  public storageLocationCopy: InventoryStorageLocation = new InventoryStorageLocation();

  public selectedInventorySystem: InventorySystem = new InventorySystem();
  // This is to populate the dropdown on the fulfillment pages
  public selectedOwnerId: string;


  constructor() {
    this.selectedStorageLocation.inventorySystemRef = new InventorySystemRef();
    this.selectedInventorySystem.nodeRef = new OrganizationRef();

  }


  public createLocation(location: InventoryStorageLocation) {
    return of(new InventoryStorageLocation());
  }

  public createStorageArea(storageArea: InventoryStorageLocation) {
    return of(new InventoryStorageLocation());
  }

  public getCurrentInventoryOwners(): Observable<InventorySystem[]> {
    return of([new InventorySystem()]);
  }


  public getCurrentInventoryOwnerSearchResults(): Observable<string[]> {
    return of(['']);
  }

  public getInventoryLocationById(inventoryLocationId: string) {
    return [];
  }

  public getInventoryLocations() {
    return [];
  }

  public getInventoryLocationsByStorageId(storageAreaId: string) {
    return [];
  }

  public getInventoryOwnerById(inventoryOwnerId: string) {
    return [];
  }

  public getInventoryOwners() {
    return [];
  }

  public getInventoryOwnersTree() {
    return [];
  }

  public getInventoryTreeByOwnerId(inventoryOwnerId: string) {
    return [];
  }

  public getLocationTypes() {
    return [];
  }

  public getOwner(id: string) {
    return of(new InventorySystem());
  }

  public getOwners() {
    return of([]);
  }

  public processOwners(currentInventoryOwners: InventorySystem[]) {
    return;
  }

  public getSelectedLocation(): Observable<InventoryStorageLocation> {
    return of(new InventoryStorageLocation());
  }

  public getSelectedOwner(): Observable<InventorySystem> {
    return of(new InventorySystem());
  }

  public lockLocation(locationId: string) {
    return of(new InventoryStorageLocation());
  }

  public lockStorageArea(storageAreaId: string) {
    return of(new InventoryStorageLocation());
  }

  public saveLocationInfo(location: InventoryStorageLocation) {
    return of(new InventoryStorageLocation());
  }

  public unlockLocation(locationId: string) {
    return of(new InventoryStorageLocation());
  }

  public getMobilePhone(owner: InventorySystem) {
    return '';
  }

  public getWorkPhone(owner: InventorySystem) {
    return '';
  }

  public setMobilePhone(owner: InventorySystem, phoneNumber: string) {
  }

  public setWorkPhone(owner: InventorySystem, phoneNumber: string) {
  }

  public getExportableData(): void {
    return;
  }

  public getSelectedStorageLocation() {
    return new InventoryStorageLocation();
  }

  public processInventorySystems(currentInventorySystems: InventorySystem[]) {

  }

  public getDescendantInventorySystemRefs(parentId: string) {
    return of([new InventorySystemRef()]);
  }

  public setFirstInventorySystemId() {

  }

  public getInventorySystems() {
    return of();
  }

  public getInventorySystemParent(inventorySystemId: string) {
    return of();
  }

  public getCurrentUserInventorySystem() {
    return of();
  }

  public getInventorySystemById(inventorySystemId: string): Observable<InventorySystem> {
    return of(new InventorySystem());
  }

  public getInventorySystemByNodeId(nodeId: string): Observable<InventorySystem> {
    return of(new InventorySystem());

  }

  public setSelectedSystem(inventorySystem: InventorySystem) {
    return;
  }

  public retrieveLocationTypes() {
    return [];
  }


}
