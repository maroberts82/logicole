import {InvPotentialExcess} from '../models/inv-potential-excess.model';
import {InvExcess} from '../models/inv-excess.model';
import {InvRecord} from '../models/inv-record.model';
import {InvExcessRequest} from '../models/inv-excess-request.model';
import { Observable, of } from 'rxjs';
import { Offer } from 'app/home/order/catalog/catalog-search/models/offer.model';

export class InvExcessServiceMock {

  public potentialExcess: InvPotentialExcess[] = [];
  public myOrgsExcessReports: InvExcess[] = [];
  public selectedPotentialExcessItem: InvPotentialExcess = new InvPotentialExcess();
  public excessDetailsSectionEditable: boolean = false;
  public selectedExcessReportItem: InvExcess = new InvExcess();
  public inventoryRecordOfSelectedPotentialExcessItem: InvRecord = new InvRecord();
  public inventoryRecordsContainingSameProductAsSelectedPotentialExcessItem: InvRecord[] = [];

  public selectedExcessRequestItem: InvExcess = new InvExcess();
  public inventoryRecordOfSelectedExcessItem: InvRecord = new InvRecord();

  public requestsForMyOrgsExcessItems: InvExcess[] = [];
  public totalQuantityOfRequestsForMyOrgsExcessItems: number[] = [];
  public myOrgsRequestsForExcessItems: InvExcess[] = [];
  public totalQuantityOfMyOrgsRequestsForExcessItems: number[] = [];
  public myCustomersRequestsForExcessItems: InvExcess[] = [];
  public myCustomersRequestsForExcessItemsNeedingLogDecision: InvExcess[] = [];
  public totalQuantityOfMyCustomersRequestsForExcessItems: number[] = [];

  private excessDetail: InvExcess;

  private reportExcessData: any[];
  private pendingRequestExcessData: any[];
  private orgRequestExcessData: any[];

  public selectedEnterpriseExcessStatus: string = '';
  public selectedEnterpriseExcessItem: InvExcess = new InvExcess();
  public selectedEnterpriseExcessItems: InvExcess[] = [];

  private savedSearchInput: string = '';

  public currentLogbaySearchResults: InvExcess[];
  public desiredQuantityOfAvailableItem: number = 0;

  public offersAssociatedWithSelectedAvailableItem: Offer[] = [];
  public offerAssociatedWithSelectedAvailableItem: Offer = new Offer();

  public acceptExcessRequestFromCustomer(reportIndex: number, requestIndex: number, excess: InvExcess) {
    return of();
  }

  public adjustExcessQty(excess: InvExcess) {
    return of();  }

  public getAllActiveExcessReports() {
    return of();  }

  public getAllExcessRequests() {
    return of();  }

  public getExcessDelinquentLogBayRequests() {
    return of();  }

  public getExcessDetail(): InvExcess {
    return this.excessDetail;
  }

  public getExcessDetailById(excessId: string) {
    return of();  }

  public getExcessReportsByOrgId(orgId: string) {
    return of();  }

  public getExcessRequestsByOrgId(orgId: string) {
    return of();  }

  public getInventoryRecordOfSelectedExcessItem(): InvRecord {
    return this.inventoryRecordOfSelectedExcessItem;
  }

  public getInventoryRecordOfSelectedPotentialExcessItem(): InvRecord {
    return this.inventoryRecordOfSelectedPotentialExcessItem;
  }

  public getInventoryRecordsContainingSameProductAsSelectedPotentialExcessItem(): InvRecord[] {
    return this.inventoryRecordsContainingSameProductAsSelectedPotentialExcessItem;
  }

  public getMyCustomersRequestsForExcessItems(): InvExcess[] {
    return this.myCustomersRequestsForExcessItems;
  }

  public getMyCustomersRequestsForExcessItemsNeedingLogDecision(): InvExcess[] {
    return this.myCustomersRequestsForExcessItemsNeedingLogDecision;
  }

  public getActiveExcessRequestsFromCustomers() {
    return of();
  }

  public getMyExcessReportsWithActiveRequests() {
    return of();
  }

  public getMyOrgsRequestsForExcessItems(): InvExcess[] {
    return this.myOrgsRequestsForExcessItems;
  }

  public getTotalQuantityOfMyOrgsRequestsForExcessItems(): number[] {
    return this.totalQuantityOfMyOrgsRequestsForExcessItems;
  }

  public getPotentialExcess(): InvPotentialExcess[] {
    return this.potentialExcess;
  }

  public getPotentialExcessByOrgId(orgId: string) {
    return of([]);
  }

  public getRequestsForMyOrgsExcessItems(): InvExcess[] {
    return this.requestsForMyOrgsExcessItems;
  }

  public getTotalQuantityOfRequestsForMyOrgsExcessItems(): number[] {
    return this.totalQuantityOfRequestsForMyOrgsExcessItems;
  }

  public getSelectedExcessReportItem(): InvExcess {
    return this.selectedExcessReportItem;
  }

  public getSelectedExcessRequestItem(): InvExcess {
    return this.selectedExcessRequestItem;
  }

  public getSelectedExcessRequestItemsExcessRequests(): InvExcessRequest[] {
     return [];
  }

  public getSelectedPotentialExcessItem(): InvPotentialExcess {
    return this.selectedPotentialExcessItem;
  }

  public rejectExcessRequestFromCustomer(reportIndex: number, requestIndex: number, excess: InvExcess) {
    return of();
  }

  public reportExcess(potentialExcess: InvPotentialExcess) {
    return of();
  }

  public requestExcess(qtyRequested: number, requestingOrganizationId: string, excess: InvExcess) {
    return of();
  }

  public returnToDRMO(excess: InvExcess) {
    return of();
  }

  public setExcessDetail(value: InvExcess) {
    this.excessDetail = value;
  }

  public setInventoryRecordOfSelectedExcessItem(value: InvRecord) {
    this.inventoryRecordOfSelectedExcessItem = value;
  }

  public setInventoryRecordOfSelectedPotentialExcessItem(value: InvRecord) {
    this.inventoryRecordOfSelectedPotentialExcessItem = value;
  }

  public setInventoryRecordsContainingSameProductAsSelectedPotentialExcessItem(value: InvRecord[]) {
    this.inventoryRecordsContainingSameProductAsSelectedPotentialExcessItem = value;
  }

  public setSelectedExcessReportItem(value: InvExcess) {
    this.selectedExcessReportItem = value;
  }

  public setSelectedExcessRequestItem(value: InvExcess) {
    this.selectedExcessRequestItem = value;
  }

  public setSelectedPotentialExcessItem(value: InvPotentialExcess) {
    this.selectedPotentialExcessItem = value;
  }

  public getSelectedEnterpriseExcessItem(): InvExcess {
    return this.selectedEnterpriseExcessItem;
  }

  public setSelectedEnterpriseExcessItem(value: InvExcess, status: string) {
    this.selectedEnterpriseExcessItem = value;
    this.selectedEnterpriseExcessStatus = status;
  }

  public doLogbaySearch() {
    return of();
  }

  public getCurrentLogbaySearchResults(): InvExcess[] {
    return this.currentLogbaySearchResults;
  }

  public getSavedSearchInput(): string {
    return this.savedSearchInput;
  }

  public setSavedSearchInput(value: string) {
    this.savedSearchInput = value;
  }

  public getAvailableItems() {
    return of();
  }

  public getAvailableItem(id: string): Observable<InvExcess> {
    return of(new InvExcess());
  }

  public getOfferAssociatedWithSelectedAvailableItem() {
    return this.offerAssociatedWithSelectedAvailableItem;
  }

  public setOfferAssociatedWithSelectedAvailableItem(value: Offer) {
    this.offerAssociatedWithSelectedAvailableItem = value;
  }

  public getOfferById(id: string): Observable<Offer> {
    return of(new Offer);
  }

  public getOffersByEnterpriseProductIdentifier(organizationId: string, enterpriseProductId: string) {
    return of();
  }

  public getShipmentStatuses() {
      return true;
  }

  public getShipmentStatus(id: string): Observable<InvExcess> {
    return of(new InvExcess());

  }

  public getDelinquentShipments() {
      return true;
  }

  public getDelinquentShipment(id: string): Observable<InvExcess> {
    return of(new InvExcess());
  }

  public getLogbayHistoryEvents() {
      return true;
  }

  public getLogbayHistoryEvent(id: string): Observable<InvExcess> {
    return of(new InvExcess());

  }

  public getExcessLogBayHistory() {
    return of();  }

  public getExcessLogBayShippingStatus() {
    return of();  }

}
