import {Injectable} from '@angular/core';
import {InventorySystem} from '../models/inv-system.model';
import {InventorySystemRef} from '../models/inv-system-ref.model';
import {InventoryStorageLocation} from '../models/inventory-storage-location.model';
import {Observable, of} from 'rxjs';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {InventoryStorageLocationRef} from '../models/inventory-storage-location-ref.model';
import {InvLocationTypeRef} from '../models/inv-location-type-ref.model';
import {LcNodeTree} from '@lc-app-models';
import {SearchInput} from '../../../models/search-input.model';

@Injectable({
  providedIn: 'root'
})
export class LocationApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.LOCATION_API, logger, http, authenticationService, loaderService);
  }


  public getInventorySystems(): Observable<Array<InventorySystem>> {
    return this.get('getInventorySystems');
  }

  public getInventorySystemsByStatus(status: string): Observable<InventorySystem[]> {
    return this.get(`getInventorySystemsByStatus?status=${status}`);
  }


  public getInventorySystemsSearchResults(searchInput: SearchInput) {
    return this.post(`getInventorySystemsSearchResults`, searchInput);
  }

  public getDescendantInventorySystemRefs(parentNodeId: string): Observable<Array<InventorySystemRef>> {
    return this.get(`getDescendantInventorySystemRefs?parentNodeId=${parentNodeId}`);
  }

  public getInventorySystemParent(inventorySystemId: string): Observable<InventorySystemRef> {
    return this.get(`getInventorySystemParent?inventorySystemId=${inventorySystemId}`);
  }

  public getParentSystemOpenLocationsByNodeId(nodeId: string): Observable<InventoryStorageLocation[]> {
    return this.get(`getParentSystemOpenLocationsByNodeId?nodeId=${nodeId}`);
  }

  public getInventorySystemById(inventorySystemId: string): Observable<InventorySystem> {
    return this.get('getInventorySystemById?inventorySystemId=' + inventorySystemId);
  }

  public getInventorySystemByNodeId(nodeId: string): Observable<InventorySystem> {
    return this.get('getInventorySystemByNodeId?nodeId=' + nodeId);
  }

  public updateInventorySystemContact(system: InventorySystem) {
    return this.post(`updateInventorySystemContact?id=${system.id}`, system.pointOfContact);
  }

  public updateInventorySystem(system: InventorySystem) {
    return this.post('updateInventorySystem', system);
  }

  public hasInventorySystemParent(inventoryNodeId: string): Observable<boolean> {
    return this.get(`hasInventorySystemParent?inventoryNodeId=${inventoryNodeId}`);
  }

  public createInventorySystem(createStorageLocations: boolean, system: InventorySystem) {
   return this.post(`createInventorySystem?createStorageLocations=${createStorageLocations}`, system);
  }

  public getStorageLocationById(storageLocationId: string): Observable<InventoryStorageLocation> {
    return this.get('getStorageLocationById?storageLocationId=' + storageLocationId);
  }

  public getStorageLocations() {
    return this.get('getStorageLocations');
  }

  public getStorageLocationsByOrgId(nodeId: string): Observable<Array<InventoryStorageLocation>> {
    return this.get('getStorageLocationsByNodeId?nodeId=' + nodeId);
  }

  public getStorageLocationRefsByOrgId(nodeId: string): Observable<Array<InventoryStorageLocationRef>> {
    return this.get(`getStorageLocationRefsByNodeId?nodeId=${nodeId}`);
  }

  public getStorageLocationsByParentId(parentId: string): Observable<Array<InventoryStorageLocation>> {
    return this.get(`getStorageLocationsByParentId?parentId=${parentId}`);
  }

  public getStorageLocationRefsByParentId(storageLocationId: string): Observable<Array<InventoryStorageLocationRef>> {
    return this.get(`getStorageLocationRefsByParentId?parentId=${storageLocationId}`);
  }

  public getLocationTypes(): Observable<Array<InvLocationTypeRef>> {
    return this.get('getLocationTypes');
  }

  public getLocationTypeRefs(): Observable<Array<InvLocationTypeRef>> {
    return this.get('getLocationTypeRefs');
  }

  public getInventorySystemByCurrentNodeId(currentOrgId: string): Observable<InventorySystem> {
    return this.get(`getInventorySystemByCurrentNodeId?currentOrgId=${currentOrgId}`);
  }

  public saveStorageLocation(storageLocation: InventoryStorageLocation) {
    return this.post('saveStorageLocation', storageLocation);
  }

  public saveStorageLocationInfo(storageLocation: InventoryStorageLocation) {
    return this.post('saveStorageLocationInfo', storageLocation);
  }


  public lockStorageLocation(storageLocationId: string) {
    return this.post('lockStorageLocation?storageLocationId=' + storageLocationId, null);
  }

  public unlockStorageLocation(storageLocationId: string) {
    return this.post('unlockStorageLocation?storageLocationId=' + storageLocationId, null);
  }

  public createStorageLocation(storageLocation: InventoryStorageLocation) {
    return this.post('createStorageLocation', storageLocation);
  }


  // tree methods
  public getInventorySystemsStorageLocationTrees(): Observable<Array<LcNodeTree<InventoryStorageLocation>>> {
    return this.get(`getInventorySystemsStorageLocationTrees`);
  }

  public getCurrentUserInventoryStorageLocationTree(): Observable<Array<LcNodeTree<InventoryStorageLocation>>> {
    return this.get(`getCurrentUserInventoryStorageLocationTree`);
  }

  public getInventoryStorageLocationTree(inventorySystemId: string): Observable<Array<LcNodeTree<InventoryStorageLocation>>> {
    return this.get(`getInventoryStorageLocationTree?inventorySystemId=${inventorySystemId}`);
  }

  public getInventoryTreeChildren(parentId: string): Observable<Array<LcNodeTree<InventoryStorageLocation>>> {
    return this.get(`getInventoryTreeChildren?parentId=${parentId}`);
  }

  public getCurrentUserInventorySystem() {
    return this.get(`getCurrentUserInventorySystem`);
  }

  public getCurrentUserRootStorageLocation(): Observable<InventoryStorageLocation> {
    return this.get(`getCurrentUserRootStorageLocation`);
  }

  /// end new tree methods


}
