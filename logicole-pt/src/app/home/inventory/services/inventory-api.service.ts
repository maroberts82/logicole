import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {InvRecord} from '../models/inv-record.model';
import {Observable} from 'rxjs';
import {InvItemStorage} from '../models/inv-item-storage.model';
import {InvItemLocation} from '../models/inv-item-location.model';
import {SearchInput} from '../../../models/search-input.model';
import {Assemblage} from '../../assemblage/models/assemblage.model';
import {Attachment, Note} from '@lc-app-models';
import {InvReplenishView} from '../models/inv-replenish-view';


@Injectable({
  providedIn: 'root'
})
export class InventoryApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.INVENTORY_API, logger, http, authenticationService, loaderService);
  }


  public addNewItemLocation(inventoryRecordId: string,
                            itemLoc: InvItemLocation): Observable<InvRecord> {
    return this.post(`addNewItemLocation?inventoryRecordId=${inventoryRecordId}`, itemLoc);
  }

  public setInventoryRecordStatus(activeStatus: boolean, record: InvRecord): Observable<InvRecord> {
    return this.post(`setInventoryRecordStatus?activeStatus=${activeStatus}`, record);
  }

  public deleteItemStorage(inventoryRecordId: string, itemLocationId: String, itemStorageId: string): Observable<InvRecord> {
    return this.post(`deleteItemStorage?inventoryRecordId=${inventoryRecordId}&itemLocationId=${itemLocationId}&itemStorageId=${itemStorageId}`, null);
  }

  public getInventoryRecordById(inventoryRecordId: string) {
    return this.get('getInventoryRecordById?inventoryRecordId=' + inventoryRecordId);
  }

  public getInventoryRecordsByLocation(locationId: string) {
    return this.get('getInventoryRecordsByLocation?locationId=' + locationId);
  }

  public getInventoryRecordsByOrgId(orgId: string) {
    return this.get('getInventoryRecordsByOrgId?orgId=' + orgId);
  }

  public getInventoryRecordsByProduct(enterpriseProductIdentifier: string) {
    return this.get('getInventoryRecordsByProduct?enterpriseProductIdentifier=' + enterpriseProductIdentifier);
  }

  // retrieve InvRecord Details
  public getInvRecordById(id): Observable<InvRecord> {
    return this.get('getInventoryRecordById?id=' + id);
  }

  public createInventoryRecord(customerItemSourcingId: string): Observable<InvRecord> {
    return this.post('createInventoryRecord', customerItemSourcingId);
  }

  public getInvRecordList(list: InvRecord[]): Observable<InvRecord[]> {
    return this.post('getInvRecordList', list);
  }

  public getStratificationCounts(inventoryRecordId: string, itemLocationId: string, condition: string) {
    return this.get('getStratificationCounts?inventoryRecordId=' + inventoryRecordId + '&itemLocationId=' + itemLocationId + '&condition=' + condition);
  }

  public getStratificationStates() {
    return this.get('getStratifications');
  }

  public removeItemLocation(inventoryRecordId: string,
                            itemLocationId: string): Observable<InvRecord> {
    return this.post('removeItemLocation?inventoryRecordId=' + inventoryRecordId + '&itemLocationId=' + itemLocationId, null);
  }

  public saveInventoryRecordInfo(record: InvRecord) {
    return this.post('saveInventoryRecordInfo', record);
  }

  public saveInventoryRecordNote(inventoryRecordId: string, note: Note) {
    return this.post(`saveInventoryRecordNote?inventoryRecordId=${inventoryRecordId}`, note);
  }

  public removeInventoryRecordNote(inventoryRecordId: string, noteId: string) {
    return this.post(`removeInventoryRecordNote?inventoryRecordId=${inventoryRecordId}&noteId=${noteId}`, null);
  }

  public saveItemLocationInfo(inventoryRecordId: string, itemLocation: InvItemLocation): Observable<InvRecord> {
    return this.post(`saveItemLocationInfo?inventoryRecordId=${inventoryRecordId}`, itemLocation);
  }

  public setItemLocationToPrimary(inventoryRecordId: string, itemLocationId: string): Observable<InvRecord> {
    return this.post(`setItemLocationToPrimary?inventoryRecordId=${inventoryRecordId}&itemLocationId=${itemLocationId}`, null);
  }

  public updateItemStorage(inventoryRecordId: string, itemLocationId: String, itemStorage: InvItemStorage): Observable<InvRecord> {
    return this.post(`updateItemStorage?inventoryRecordId=${inventoryRecordId}&itemLocationId=${itemLocationId}`, itemStorage);
  }

  public findInventoryRecords(searchString: string, itemStatus: string): Observable<Array<InvRecord>> {
    return this.get(`findInventoryRecords?searchString=${searchString}&itemStatus=${itemStatus}`);
  }

  public getInventoryRecordsSearchResults(itemStatus: string, nodeId: string, searchInput: SearchInput) {
    return this.post(`getInventoryRecordsSearchResults?itemStatus=` + itemStatus + '&nodeId=' + nodeId, searchInput);
  }

  public getCustomerReplenishmentSearchResults(nodeId: string, itemType: string, searchInput: SearchInput) {
    return this.post(`getCustomerReplenishmentSearchResults?nodeId=`  + nodeId + '&itemType=' + itemType, searchInput);
  }

  public createReplenishmentDueOut(listOfReplenishRecs: Array<InvReplenishView>): Observable<Array<InvReplenishView>> {
    return this.post('createDueOut', listOfReplenishRecs);
  }

  public getItemById(itemId: string) {
    return this.get(`getItemById?itemId=${itemId}`);
  }

  public saveInventoryRecordForAssemblage(record: InvRecord) {
    return this.post('saveInventoryRecordForAssemblage', record);
  }

  public transferInventoryRecordForAssemblage(destinationInventoryRecord) {
    return this.post('transferInventoryRecordForAssemblage', destinationInventoryRecord);
  }

  public updateInventoryRecords(record: InvRecord[]) {
    return this.post('updateInventoryRecords', record);
  }

  public deleteInventoryRecordForAssemblage(record: InvRecord) {
    return this.post('deleteInventoryRecordForAssemblage', record);
  }

  public getInventoryRecordByAssemblageAndItem(assemblageId: string, itemId: string) {
    return this.get(`getInventoryRecordByAssemblageAndItem?assemblageId=${assemblageId}&itemId=${itemId}`);
  }

  public getInventoryRecordsForAssemblages(assemblages: Assemblage[]): Observable<Array<InvRecord>>  {
    return this.post('getInventoryRecordsForAssemblages', assemblages);
  }

  public saveAttachment(inventoryRecordId: string, attachment: Attachment): Observable<Attachment> {
    return this.post(`saveInventoryRecordAttachment?inventoryRecordId=${inventoryRecordId}`, attachment);
  }

  public removeAttachment(inventoryRecordId: string, fileId: string): Observable<InvRecord> {
    return this.post(`removeInventoryRecordAttachment?inventoryRecordId=${inventoryRecordId}&fileId=${fileId}`, null);
  }

  public getMaxUploadSize(): Observable<number> {
    return this.get(`getMaxInventoryRecordAttachmentSize`);
  }

  public addNoteToPicklist(picklistId: string, note: Note){
    return this.post('addNoteToPicklist?picklistId=' + picklistId, note);
  }

  public savePicklistNote(picklistId: string, note: Note) {
    return this.post(`savePicklistNote?picklistId=${picklistId}`, note);
  }

  public removePicklistNote(picklistId: string, noteId: string) {
    return this.post(`removePicklistNote?picklistId=${picklistId}&noteId=${noteId}`, null);
  }

}
