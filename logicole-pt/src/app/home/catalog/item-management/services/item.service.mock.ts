import {ItemSummary} from '../models/item-summary.model';
import {Item} from '../../models/item.model';
import {EnterpriseSourcing} from '../../models/enterprise-sourcing.model';
import {Catalog} from '../../models/catalog.model';
import {BehaviorSubject, of} from 'rxjs';
import {SuggestedItem} from '../../models/suggested-item.model';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {ItemApiService} from './item-api.service';
import {UtilService} from '../../../../services/util.service';
import {tap} from 'rxjs/operators';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchInput} from '../../../../models/search-input.model';
import {PackagingDetail} from '../../models/packaging-detail.model';

export class ItemServiceMock {
  public allItemSearchSummaries: Array<ItemSummary> = [];
  public displayedItemSearchSummaries: Array<ItemSummary> = [];
  public selectedItemSearchSummaries: Array<ItemSummary> = [];
  public selectedItemSummary: ItemSummary = new ItemSummary();
  public selectedItem: Item = new Item();
  public relatedEnterpriseSourcingRecords: Array<EnterpriseSourcing> = [];
  public displayedItemSourcingRecords: Array<EnterpriseSourcing> = [];
  public isItemInfoFormEnabled = false;
  public newItem = false;
  public confirmingDelete: boolean = false;
  public addingItemToCatalog: boolean = false;
  public addingToItem: boolean = true;
  public isMMCItem: boolean = false;
  public customerItemSourceCopy: Catalog = new Catalog();
  public isDeleted: boolean = false;
  public canEditInfoSection: boolean = false;
  public itemData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public suggestedItems: Array<SuggestedItem> = [];
  public suggestedSearchItem = new Item();
  public isCardBeingEdited: boolean = false;

  constructor() {
    this.canEditInfoSection = true; // TODO this will be a permission check;

  }

  public displaySingleItem(itemSummary: ItemSummary): void {
    this.selectedItemSummary = itemSummary;
    // this.retrieveItem(itemSummary, true);
  }

  public updateItem(itemToUpdate: Item) {
    return of();
  }

  public createNewItem() {
    this.confirmingDelete = false;
    this.isDeleted = false;
    this.isItemInfoFormEnabled = true;
    this.newItem = true;
    this.addingToItem = true;
  }

  public getItemSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]) {
    return of();
  }

  public getItemDetails(searchText: string) {
    return of();
  }

  public resetStates() {
    this.confirmingDelete = false;
    this.newItem = false;
    this.isDeleted = false;
    this.isItemInfoFormEnabled = false;
  }

  public getProvisionalEPI(manufacturerName: string, manufacturerPartNumber: string) {
    return of();
  }

  public findMmcItems(manufacturerName: string, manufacturerPartNumber: string, ndc: string) {
    return of();
  }

  public findExistingItems(manufacturerName: string, manufacturerPartNumber: string, ndc: string) {
    return of();
  }

  public createNewPackagingRecord(): PackagingDetail {
    const packaging: PackagingDetail = new PackagingDetail();
    packaging.packageUnit = 'EA';
    packaging.packageUnitText = 'Each';
    packaging.packageQuantity = 1;
    return packaging;
  }

  public applyFieldEditsToItem(item: Item): void {
  }

  public validatePackageQuantities(item: Item): string | null {
    return null;
  }
}
