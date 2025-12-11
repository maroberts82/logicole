import {Injectable} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {InvExcessApiService} from './inv-excess-api.service';
import {InvExcess} from '../models/inv-excess.model';
import {InvPotentialExcess} from '../models/inv-potential-excess.model';
import {InvRecord} from '../models/inv-record.model';
import {Observable} from 'rxjs';
import {InvExcessOfferApiService} from './inv-excess-offer-api.service';
import {InvExcessRequest} from '../models/inv-excess-request.model';
import {InventorySystem} from '../models/inv-system.model';
import { takeUntil, tap } from 'rxjs/operators';
import { Offer } from 'app/home/order/catalog/catalog-search/models/offer.model';

@Injectable({
  providedIn: 'root'
})
export class InvExcessService {

  public potentialExcess: InvPotentialExcess[] = [];
  public myOrgsExcessReports: InvExcess[] = [];
  // public selectedInventoryOwnerOnExcessView: InvOwner = new InvOwner();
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

  constructor(private logger: LoggerService,
              private invExcessApiService: InvExcessApiService,
              private invExcessOfferApiService: InvExcessOfferApiService) {

    this.logger.debug(`starting InvExcessService`);
  }

  public acceptExcessRequestFromCustomer(reportIndex: number, requestIndex: number, excess: InvExcess) {
    return this.invExcessApiService.acceptExcessRequestFromCustomer(reportIndex, requestIndex, excess).toPromise().then(result => {
      this.logger.debug(`acceptExcessRequestFromCustomer() result = ${JSON.stringify(result)}`);
      return true;
    }, (error) => {
      this.logger.debug(`acceptExcessRequestFromCustomer() error = ${JSON.stringify(error)}`);
      return false;
    });
  }

  public adjustExcessQty(excess: InvExcess) {
    return this.invExcessApiService.adjustExcessQty(excess).toPromise().then(result => {
      this.logger.debug(`adjustExcessQty() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      this.logger.debug(`adjustExcessQty() error = ${JSON.stringify(error)}`);
      return null;
    });
  }

  public getAllActiveExcessReports() {
    return this.invExcessApiService.getAllActiveExcessReports().toPromise().then(result => {
      // this.logger.debug(`getAllExcessRequests() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      // this.notificationService.errorMsg('There was a problem retrieving All Excess Requests.', 'Error Message', {positionClass: 'toast-top-center'});
      return [];
    });
  }

  public getAllExcessRequests() {
    return this.invExcessApiService.getAllExcessRequests().toPromise().then(result => {
      // this.logger.debug(`getAllExcessRequests() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      // this.notificationService.errorMsg('There was a problem retrieving All Excess Requests.', 'Error Message', {positionClass: 'toast-top-center'});
      return [];
    });
  }

  public getExcessDelinquentLogBayRequests() {
    return this.invExcessApiService.getExcessDelinquentLogBayRequests().toPromise().then(result => {
      // this.logger.debug(`getExcessDelinquentLogBayRequests() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      // this.notificationService.errorMsg('There was a problem retrieving Excess Delinquent LogBay Requests.', 'Error Message', {positionClass: 'toast-top-center'});
      return [];
    });
  }

  public getExcessDetail(): InvExcess {
    // this.logger.debug(`retrieved this.excessDetail = ${JSON.stringify(this.excessDetail)}`);
    return this.excessDetail;
  }

  public getExcessDetailById(excessId: string) {
    return this.invExcessApiService.getExcessDetailById(excessId).toPromise().then(result => {
      // this.logger.debug(`getExcessDetailById() result = ${JSON.stringify(result)}`);
      this.excessDetail = result;
      // this.logger.debug(`getExcessDetailById() this.excessDetail = ${JSON.stringify(this.excessDetail)}`);
      return this.excessDetail;
    }, (error) => {
      this.excessDetail = new InvExcess();
      this.logger.error(`getExcessDetailById() failed - this.excessDetail = ${JSON.stringify(this.excessDetail)}`);
      return this.excessDetail;
    });
  }

  public getExcessReportsByOrgId(orgId: string) {
    return this.invExcessApiService.getExcessReportsByOrgId(orgId)
      .pipe(tap(result => {
      // this.logger.debug(`getExcessReportsByOrgId() result = ${JSON.stringify(result)}`);
      this.myOrgsExcessReports = result;
      this.logger.debug(`getExcessReportsByOrgId() this.myOrgsExcessReports = ${JSON.stringify(this.myOrgsExcessReports)}`);
      return this.myOrgsExcessReports;
    }, (error) => {
      this.myOrgsExcessReports = [];
      this.logger.error(`getExcessReportsByOrgId() failed - error = ${JSON.stringify(error)}`);
      return this.myOrgsExcessReports;
    }));
  }

  public getExcessRequestsByOrgId(orgId: string) {
    return this.invExcessApiService.getExcessRequestsByOrgId(orgId)
      .pipe(tap(result => {
      // this.logger.debug(`getExcessRequestsByOrgId() result = ${JSON.stringify(result)}`);
      this.myOrgsRequestsForExcessItems = result;
      // this.logger.debug(`getExcessRequestsByOrgId() this.myOrgsRequestsForExcessItems = ${JSON.stringify(this.myOrgsRequestsForExcessItems)}`);
      for (let i = 0; i < this.myOrgsRequestsForExcessItems.length; i++) {
        this.totalQuantityOfMyOrgsRequestsForExcessItems[i] = 0;
        for (let j = 0; j < this.myOrgsRequestsForExcessItems[i].excessRequests.length; j++) {
          this.totalQuantityOfMyOrgsRequestsForExcessItems[i] += this.myOrgsRequestsForExcessItems[i].excessRequests[j].requestedQty;
          // this.logger.debug(`i = ${i}`);
          // this.logger.debug(`this.totalQuantityOfMyOrgsRequestsForExcessItems[i] = ${JSON.stringify(this.totalQuantityOfMyOrgsRequestsForExcessItems[i])}`);
        }
      }
      return this.myOrgsRequestsForExcessItems;
    }, (error) => {
      this.myOrgsRequestsForExcessItems = [];
      this.totalQuantityOfMyOrgsRequestsForExcessItems = [];
      this.logger.error(`getExcessRequestsByOrgId() failed - this.myOrgsRequestsForExcessItems = ${JSON.stringify(this.myOrgsRequestsForExcessItems)}`);
      return this.myOrgsRequestsForExcessItems;
    }));
  }

  public getInventoryRecordOfSelectedExcessItem(): InvRecord {
    // this.logger.debug(`retrieved this.inventoryRecordOfSelectedExcessItem = ${JSON.stringify(this.inventoryRecordOfSelectedExcessItem)}`);
    return this.inventoryRecordOfSelectedExcessItem;
  }

  public getInventoryRecordOfSelectedPotentialExcessItem(): InvRecord {
    // this.logger.debug(`retrieved this.inventoryRecordOfSelectedPotentialExcessItem = ${JSON.stringify(this.inventoryRecordOfSelectedPotentialExcessItem)}`);
    return this.inventoryRecordOfSelectedPotentialExcessItem;
  }

  public getInventoryRecordsContainingSameProductAsSelectedPotentialExcessItem(): InvRecord[] {
    // this.logger.debug(`get inventoryRecordsContainingSameProductAsSelectedPotentialExcessItem = ${JSON.stringify(this.inventoryRecordsContainingSameProductAsSelectedPotentialExcessItem)}`);
    return this.inventoryRecordsContainingSameProductAsSelectedPotentialExcessItem;
  }

  public getMyCustomersRequestsForExcessItems(): InvExcess[] {
    return this.myCustomersRequestsForExcessItems;
  }

  public getMyCustomersRequestsForExcessItemsNeedingLogDecision(): InvExcess[] {
    return this.myCustomersRequestsForExcessItemsNeedingLogDecision;
  }

  public getActiveExcessRequestsFromCustomers() {
    return this.invExcessApiService.getActiveExcessRequestsFromCustomers()
      .pipe(tap(result => {
      // this.logger.debug(`getActiveExcessRequestsFromCustomers() result = ${JSON.stringify(result)}`);
      this.myCustomersRequestsForExcessItems = result;
      this.logger.debug(`getActiveExcessRequestsFromCustomers() this.myCustomersRequestsForExcessItems = ${JSON.stringify(this.myCustomersRequestsForExcessItems)}`);
      this.myCustomersRequestsForExcessItemsNeedingLogDecision = [];
      for (let i = 0; i < this.myCustomersRequestsForExcessItems.length; i++) {
        this.totalQuantityOfMyCustomersRequestsForExcessItems[i] = 0;
        let foundRequestNeedingLogDecision = false;
        for (let j = 0; j < this.myCustomersRequestsForExcessItems[i].excessRequests.length; j++) {
          this.totalQuantityOfMyCustomersRequestsForExcessItems[i] += this.myCustomersRequestsForExcessItems[i].excessRequests[j].requestedQty;
          // this.logger.debug(`i = ${i}`);
          // this.logger.debug(`this.totalQuantityOfMyOrgsRequestsForExcessItems[i] = ${JSON.stringify(this.totalQuantityOfMyOrgsRequestsForExcessItems[i])}`);
          if (this.myCustomersRequestsForExcessItems[i].excessRequests[j].isActive && !this.myCustomersRequestsForExcessItems[i].excessRequests[j].isRequestForLog) {
            foundRequestNeedingLogDecision = true;
          }
        }
        if (foundRequestNeedingLogDecision) {
          this.myCustomersRequestsForExcessItemsNeedingLogDecision.push(this.myCustomersRequestsForExcessItems[i]);
        }
      }
      this.logger.debug(`this.myCustomersRequestsForExcessItemsNeedingLogDecision = ${JSON.stringify(this.myCustomersRequestsForExcessItemsNeedingLogDecision)}`);
      return this.myCustomersRequestsForExcessItems;
    }, (error) => {
      this.myCustomersRequestsForExcessItems = [];
      this.myCustomersRequestsForExcessItemsNeedingLogDecision = [];
      this.totalQuantityOfMyCustomersRequestsForExcessItems = [];
      this.logger.error(`getActiveExcessRequestsFromCustomers() failed - this.myCustomersRequestsForExcessItems = ${JSON.stringify(this.myCustomersRequestsForExcessItems)}`);
      return this.myCustomersRequestsForExcessItems;
    }));
  }

  public getMyExcessReportsWithActiveRequests() {
    return this.invExcessApiService.getMyExcessReportsWithActiveRequests()
      .pipe(
        tap(result => {
      this.requestsForMyOrgsExcessItems = result;
      this.logger.debug(`getMyExcessReportsWithActiveRequests() this.requestsForMyOrgsExcessItems = ${JSON.stringify(this.requestsForMyOrgsExcessItems)}`);
      for (let i = 0; i < this.requestsForMyOrgsExcessItems.length; i++) {
        this.totalQuantityOfRequestsForMyOrgsExcessItems[i] = 0;
        for (let j = 0; j < this.requestsForMyOrgsExcessItems[i].excessRequests.length; j++) {
          this.totalQuantityOfRequestsForMyOrgsExcessItems[i] += this.requestsForMyOrgsExcessItems[i].excessRequests[j].requestedQty;
        }
      }
      return result;
    }, (error) => {
      this.requestsForMyOrgsExcessItems = [];
      this.totalQuantityOfRequestsForMyOrgsExcessItems = [];
      this.logger.error(`getMyExcessReportsWithActiveRequests() failed - this.requestsForMyOrgsExcessItems = ${JSON.stringify(this.requestsForMyOrgsExcessItems)}`);
      return this.requestsForMyOrgsExcessItems;
    }));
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
    this.potentialExcess = [];
    return this.invExcessApiService.getPotentialExcessByOrgId(orgId)
      .pipe(
        tap((result) => {
          this.logger.debug(`getPotentialExcessByOrgId() result = ${JSON.stringify(result)}`);
          for (let i = 0; i < result.length; i++) {
            this.potentialExcess.push(new InvPotentialExcess(result[i]));
          }
          this.logger.debug(`getPotentialExcessByOrgId() this.potentialExcess = ${JSON.stringify(this.potentialExcess)}`);
          return this.potentialExcess;
        }, (error) => {
          this.potentialExcess = [];
          this.logger.error(`getPotentialExcessByOrgId() failed - this.potentialExcess = ${JSON.stringify(this.potentialExcess)}`);
          return this.potentialExcess;
        }));
  }

  public getRequestsForMyOrgsExcessItems(): InvExcess[] {
    return this.requestsForMyOrgsExcessItems;
  }

  public getTotalQuantityOfRequestsForMyOrgsExcessItems(): number[] {
    return this.totalQuantityOfRequestsForMyOrgsExcessItems;
  }

  public getSelectedExcessReportItem(): InvExcess {
    // this.logger.debug(`retrieved this.selectedExcessReportItem = ${JSON.stringify(this.selectedExcessReportItem)}`);
    return this.selectedExcessReportItem;
  }

  public getSelectedExcessRequestItem(): InvExcess {
    // this.logger.debug(`retrieved this.selectedExcessRequestItem = ${JSON.stringify(this.selectedExcessRequestItem)}`);
    return this.selectedExcessRequestItem;
  }

  public getSelectedExcessRequestItemsExcessRequests(): InvExcessRequest[] {
    // this.logger.debug(`retrieved this.selectedExcessRequestItem = ${JSON.stringify(this.selectedExcessRequestItem)}`);
    if (this.selectedExcessRequestItem.excessRequests.length > 0) {
      return this.selectedExcessRequestItem.excessRequests;
    } else {
      return [];
    }
  }

  public getSelectedPotentialExcessItem(): InvPotentialExcess {
    // this.logger.debug(`retrieved this.selectedPotentialExcessItem = ${JSON.stringify(this.selectedPotentialExcessItem)}`);
    return this.selectedPotentialExcessItem;
  }

  public rejectExcessRequestFromCustomer(reportIndex: number, requestIndex: number, excess: InvExcess) {
    return this.invExcessApiService.rejectExcessRequestFromCustomer(reportIndex, requestIndex, excess).toPromise().then(result => {
      this.logger.debug(`rejectExcessRequestFromCustomer() result = ${JSON.stringify(result)}`);
      return true;
    }, (error) => {
      this.logger.debug(`rejectExcessRequestFromCustomer() error = ${JSON.stringify(error)}`);
      return false;
    });
  }

  public reportExcess(potentialExcess: InvPotentialExcess) {
    return this.invExcessApiService.reportExcess(potentialExcess).toPromise().then(result => {
      // this.logger.debug(`reportExcess() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      // this.notificationService.errorMsg('There was a problem reporting Excess.', 'Error Message', {positionClass: 'toast-top-center'});
      return false;
    });
  }

  public requestExcess(qtyRequested: number, requestingOrganizationId: string, excess: InvExcess) {
    return this.invExcessApiService.requestExcess(qtyRequested, requestingOrganizationId, excess).toPromise().then(result => {
      this.logger.debug(`requestExcess() result = ${JSON.stringify(result)}`);
      return true;
    }, (error) => {
      this.logger.debug(`requestExcess() error = ${JSON.stringify(error)}`);
      return false;
    });
  }

  public returnToDRMO(excess: InvExcess) {
    return this.invExcessApiService.returnToDRMO(excess).toPromise().then(result => {
      this.logger.debug(`returnToDRMO() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      this.logger.debug(`returnToDRMO() error = ${JSON.stringify(error)}`);
      return null;
    });
  }

  public setExcessDetail(value: InvExcess) {
    this.excessDetail = value;
    // this.logger.debug(`saved this.excessDetail = ${JSON.stringify(this.excessDetail)}`);
  }

  public setInventoryRecordOfSelectedExcessItem(value: InvRecord) {
    this.inventoryRecordOfSelectedExcessItem = value;
    // this.logger.debug(`saved this.inventoryRecordOfSelectedExcessItem = ${JSON.stringify(this.inventoryRecordOfSelectedExcessItem)}`);
  }

  public setInventoryRecordOfSelectedPotentialExcessItem(value: InvRecord) {
    this.inventoryRecordOfSelectedPotentialExcessItem = value;
    // this.logger.debug(`saved this.inventoryRecordOfSelectedPotentialExcessItem = ${JSON.stringify(this.inventoryRecordOfSelectedPotentialExcessItem)}`);
  }

  public setInventoryRecordsContainingSameProductAsSelectedPotentialExcessItem(value: InvRecord[]) {
    this.inventoryRecordsContainingSameProductAsSelectedPotentialExcessItem = value;
    // this.logger.debug(`set inventoryRecordsContainingSameProductAsSelectedPotentialExcessItem = ${JSON.stringify(this.inventoryRecordsContainingSameProductAsSelectedPotentialExcessItem)}`);
  }

  public setSelectedExcessReportItem(value: InvExcess) {
    this.selectedExcessReportItem = value;
    // this.logger.debug(`saved this.selectedExcessReportItem = ${JSON.stringify(this.selectedExcessReportItem)}`);
  }

  public setSelectedExcessRequestItem(value: InvExcess) {
    this.selectedExcessRequestItem = value;
    // this.logger.debug(`saved this.selectedExcessRequestItem = ${JSON.stringify(this.selectedExcessRequestItem)}`);
  }

  public setSelectedPotentialExcessItem(value: InvPotentialExcess) {
    this.selectedPotentialExcessItem = value;
    // this.logger.debug(`saved this.selectedPotentialExcessItem = ${JSON.stringify(this.selectedPotentialExcessItem)}`);
  }

  public getSelectedEnterpriseExcessItem(): InvExcess {
    return this.selectedEnterpriseExcessItem;
  }

  public setSelectedEnterpriseExcessItem(value: InvExcess, status: string) {
    this.selectedEnterpriseExcessItem = value;
    this.selectedEnterpriseExcessStatus = status;
  }

  public doLogbaySearch() {
    return this.invExcessApiService.searchLogBay(this.savedSearchInput, true, true).toPromise().then(result => {
      // this.logger.debug(`doLogbaySearch() result = ${JSON.stringify(result)}`);
      this.currentLogbaySearchResults = result;
      // this.logger.debug(`doLogbaySearch() this.currentLogbaySearchResults = ${JSON.stringify(this.currentLogbaySearchResults)}`);
      return true;
    }, (error) => {
      this.currentLogbaySearchResults = [];
      this.logger.error(`doLogbaySearch() failed - this.currentLogbaySearchResults = ${JSON.stringify(this.currentLogbaySearchResults)}`);
      return false;
    });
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
    return this.invExcessApiService.getAllAvailableLogBayItems()
      .pipe(tap(result => {
        this.selectedEnterpriseExcessItems = result;
      return true;
    }, (error) => {
      this.selectedEnterpriseExcessItems = [];
      return false;
    }));
  }

  public getAvailableItem(id: string): Observable<InvExcess> {
    return this.invExcessApiService.getExcessDetailById(id);
  }

  public getOfferAssociatedWithSelectedAvailableItem() {
    return this.offerAssociatedWithSelectedAvailableItem;
  }

  public setOfferAssociatedWithSelectedAvailableItem(value: Offer) {
    this.offerAssociatedWithSelectedAvailableItem = value;
  }

  public getOfferById(id: string): Observable<Offer> {
    return this.invExcessOfferApiService.getOfferById(id);
  }

  public getOffersByEnterpriseProductIdentifier(organizationId: string, enterpriseProductId: string) {
    return this.invExcessOfferApiService.getOfferByEnterpriseProductIdentifier(organizationId, enterpriseProductId).toPromise().then(result => {
      // this.logger.debug(`getOffersByEnterpriseProductIdentifier() result = ${JSON.stringify(result)}`);
      this.offersAssociatedWithSelectedAvailableItem = result;
      this.offerAssociatedWithSelectedAvailableItem = this.offersAssociatedWithSelectedAvailableItem[0];
      if (this.offerAssociatedWithSelectedAvailableItem.product.productImages === undefined ||
        this.offerAssociatedWithSelectedAvailableItem.product.productImages === null ||
        this.offerAssociatedWithSelectedAvailableItem.product.productImages.length < 1) {
        this.offerAssociatedWithSelectedAvailableItem.product.productImages = ['/assets/images/imageNotAvailable.jpg'];
      }
      // this.logger.debug(`getOffersByEnterpriseProductIdentifier() this.offerAssociatedWithSelectedAvailableItem = ${JSON.stringify(this.offerAssociatedWithSelectedAvailableItem)}`);
      return true;
    }, (eror) => {
      this.offersAssociatedWithSelectedAvailableItem = [];
      this.offerAssociatedWithSelectedAvailableItem = null;
      this.logger.error(`getOffersByEnterpriseProductIdentifier() failed - this.offerAssociatedWithSelectedAvailableItem = ${JSON.stringify(this.offerAssociatedWithSelectedAvailableItem)}`);
      return false;
    });
  }

  public getShipmentStatuses() {
    return this.invExcessApiService.getExcessLogBayShippingStatus().toPromise().then(result => {
      this.selectedEnterpriseExcessItems = result;
      return true;
    }, (error) => {
      this.selectedEnterpriseExcessItems = [];
      return false;
    });
  }

  public getShipmentStatus(id: string): Observable<InvExcess> {
    return this.invExcessApiService.getExcessDetailById(id);
  }

  public getDelinquentShipments() {
    return this.invExcessApiService.getExcessDelinquentLogBayRequests().toPromise().then(result => {
      this.selectedEnterpriseExcessItems = result;
      return true;
    }, (error) => {
      this.selectedEnterpriseExcessItems = [];
      return false;
    });
  }

  public getDelinquentShipment(id: string): Observable<InvExcess> {
    return this.invExcessApiService.getExcessDetailById(id);
  }

  public getLogbayHistoryEvents() {
    return this.invExcessApiService.getExcessLogBayHistory().toPromise().then(result => {
      this.selectedEnterpriseExcessItems = result;
      return true;
    }, (error) => {
      this.selectedEnterpriseExcessItems = [];
      return false;
    });
  }

  public getLogbayHistoryEvent(id: string): Observable<InvExcess> {
    return this.invExcessApiService.getExcessDetailById(id);
  }

  public getExcessLogBayHistory() {
    return this.invExcessApiService.getExcessLogBayHistory().toPromise().then(result => {
      // this.logger.debug(`getExcessLogBayHistory() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      // this.notificationService.errorMsg('There was a problem retrieving Excess LogBay History.', 'Error Message', {positionClass: 'toast-top-center'});
      return [];
    });
  }

  public getExcessLogBayShippingStatus() {
    return this.invExcessApiService.getExcessLogBayShippingStatus().toPromise().then(result => {
      // this.logger.debug(`getExcessLogBayShippingStatus() result = ${JSON.stringify(result)}`);
      return result;
    }, (error) => {
      // this.notificationService.errorMsg('There was a problem retrieving Excess LogBay Shipping Status.', 'Error Message', {positionClass: 'toast-top-center'});
      return [];
    });
  }
}
