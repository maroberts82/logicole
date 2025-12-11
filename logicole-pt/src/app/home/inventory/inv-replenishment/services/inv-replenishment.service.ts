import { Injectable } from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchInput} from '../../../../models/search-input.model';
import {InventoryApiService} from '../../services/inventory-api.service';
import {InvReplenishView} from '../../models/inv-replenish-view';
import {NotificationService} from '@lc-services/*';

@Injectable({
  providedIn: 'root'
})
export class InvReplenishmentService {

  public readonly STOCKED: string = 'Stocked';
  public readonly NONSTOCKED: string = 'Non-Stocked';
  public stockedSelection: string;
  public disableAddToCartButtonSubj: Subject<boolean> = new Subject<boolean>();
  public disableAddToCartButton$ = this.disableAddToCartButtonSubj.asObservable();
  public totalReplenishmentQty: number = null;
  public totalReplenishmentCost: number = null;
  public itemIdentifierToQuantityCostMap: Map<string, QuantityAndCost>;  // structure used for sum of total quantities and cost across all pages, also used in validation
  public returnedSearchResults: Array<InvReplenishView>; // Array<InvReplenishSearchRec>;

  constructor(private inventoryApiService: InventoryApiService, public notificationService: NotificationService) {
    this.returnedSearchResults = [];
    this.itemIdentifierToQuantityCostMap = new Map<string, QuantityAndCost>();
    this.totalReplenishmentCost = this.totalReplenishmentQty = 0;
  }

  public quantityChanges(qtyChangeRecord: InvReplenishView) {
    let haveIllegalState = false;
    let sumQuant = 0;

    const indexOfInputEntryChange = this.returnedSearchResults.findIndex(x =>
      x.enterpriseProductIdentifier === qtyChangeRecord.enterpriseProductIdentifier && x.locationRef.name === qtyChangeRecord.locationRef?.name);

    this.returnedSearchResults[indexOfInputEntryChange].replenishmentAmount = qtyChangeRecord.replenishmentQuantity > 0
      ? qtyChangeRecord.replenishmentQuantity * qtyChangeRecord.unitPrice
      : null;

    this.setMapTotalsAfterChange(qtyChangeRecord);
    this.totalReplenishmentQty = 0;
    this.itemIdentifierToQuantityCostMap.forEach(entry => { this.totalReplenishmentQty = this.totalReplenishmentQty + entry.quantity; });

    this.totalReplenishmentCost = 0;
    this.itemIdentifierToQuantityCostMap.forEach(entry => { this.totalReplenishmentCost = this.totalReplenishmentCost + entry.cost; });

    Array.from(this.itemIdentifierToQuantityCostMap).forEach(([key, value]) => {
      sumQuant = sumQuant + value.quantity;
      if (!haveIllegalState) {
        if (value.maxLevelAmount !== 0) {
          if (value.quantity !== null) {
            if (value.quantity > 0) {
              if (value.quantity > value.maxLevelAmount) {
                haveIllegalState = true;
              }
            }
          }
        }
      }
    });
    if (sumQuant === 0) {
      haveIllegalState = true;
    } else if (sumQuant % 1 !== 0) {
      haveIllegalState = true;
      this.notificationService.errorMsgWithHtml('Please enter a whole number for the replenishment quantity.', 'Whole Number Replenishment Amounts');
    }

    this.disableAddToCartButtonSubj.next(haveIllegalState);
  }

  public clearResultsAfterSearchOrRefreshClicked() {
    this.returnedSearchResults?.map(rec => {
      rec.replenishmentQuantity = null;
      rec.replenishmentAmount = null;
    });
    this.totalReplenishmentCost = null;
    this.totalReplenishmentQty = null;
    this.itemIdentifierToQuantityCostMap.clear();
  }

  public getManualReplenishmentSearchResultsAndAggregations(searchString: string, nodeId: string, itemType: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchString;
    searchInput.searchCriteria = searchCriteria;
    return this.inventoryApiService.getCustomerReplenishmentSearchResults(nodeId, itemType, searchInput);

  }

  private setMapTotalsAfterChange(qtyChangeRecord: InvReplenishView): void {
    this.itemIdentifierToQuantityCostMap.set(qtyChangeRecord.enterpriseProductIdentifier + qtyChangeRecord.locationRef.name,
      new QuantityAndCost(qtyChangeRecord.replenishmentQuantity,
          qtyChangeRecord.replenishmentQuantity * qtyChangeRecord.unitPrice,
               qtyChangeRecord.level ));
  }

  public createReplenishmentDueOut(listOfReplenishRecs: Array<InvReplenishView>): Observable<Array<InvReplenishView>> {
    return this.inventoryApiService.createReplenishmentDueOut(listOfReplenishRecs);
  }
}

// LOCAL CLASS...ALLOWED?
export class QuantityAndCost{
  public quantity: number;
  public cost: number;
  public maxLevelAmount: number;

  public constructor(quantity, cost, maxLevelAmount) {
    this.quantity = quantity;
    this.cost = cost;
    this.maxLevelAmount = maxLevelAmount;
  }
}
