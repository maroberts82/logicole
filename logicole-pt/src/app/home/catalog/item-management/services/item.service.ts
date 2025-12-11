import {Injectable, OnDestroy} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {ItemApiService} from './item-api.service';
import {Item} from '../../models/item.model';
import {ItemSummary} from '../models/item-summary.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchInput} from '../../../../models/search-input.model';
import {EnterpriseSourcing} from '../../models/enterprise-sourcing.model';
import {BehaviorSubject, Observable, Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {Catalog} from '../../models/catalog.model';
import {NotificationService} from '@lc-services/*';
import {SuggestedItem} from '../../models/suggested-item.model';
import {UtilService} from '../../../../services/util.service';
import {CatalogService} from '../../catalog-management/services/catalog.service';
import {ItemUpdateRequest} from '../models/item-update-request.model';
import {ItemUpdateResult} from '../models/item-update-result.model';
import {ExpandCollapseEditService} from '../../common/components/form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {PackagingDetail} from '../../models/packaging-detail.model';
import {NomenclatureRef} from '../../../asset/classification/nomenclature/models/nomenclature-ref.model';
import {TextValue} from '../../../../models/text-value.model';


@Injectable(
  {providedIn: 'root'}
)
export class ItemService implements OnDestroy{
  public allItemSearchSummaries: Array<ItemSummary> = [];
  public displayedItemSearchSummaries: Array<ItemSummary> = [];
  public selectedItemSearchSummaries: Array<ItemSummary> = [];
  public selectedItemSummary: ItemSummary = new ItemSummary();
  public relatedEnterpriseSourcingRecords: Array<EnterpriseSourcing> = [];
  public displayedItemSourcingRecords: Array<EnterpriseSourcing> = [];
  public isItemInfoFormEnabled = false;
  public newItem = false;
  public isNewCatalogItemSearch = false;
  public confirmingDelete: boolean = false;
  public addingItemToCatalog: boolean = false;
  public addingToItem: boolean = true;
  public editingItemInItem:boolean = false;
  public isMMCItem: boolean = false;
  public customerItemSourceCopy: Catalog = new Catalog();
  public isDeleted: boolean = false;
  public canEditInfoSection: boolean = false;
  public itemData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public suggestedItems: Array<SuggestedItem> = [];
  public showSuggestedItemSearchResults: boolean = false;
  public suggestedSearchItem = new Item();
  public suggestedItem:SuggestedItem = new SuggestedItem();
  public nomenclatureRefs: Array<NomenclatureRef> = [];
  public nomenclatureList: TextValue[];
  public isLoadingNomenclatures: boolean = false;

  private _initialItem: Item = new Item();
  private _selectedItem: Item = new Item();
  public searchInput: string = '';
  public isSearchFromNavigation: boolean = false;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private itemApiService: ItemApiService,
              private catalogService: CatalogService,
              private expandCollapseEditService: ExpandCollapseEditService,
              private utilService: UtilService) {
    this.canEditInfoSection = true; // TODO this will be a permission check;

  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public displaySingleItem(itemSummary: ItemSummary): void {
    this.selectedItemSummary = itemSummary;
    // this.retrieveItem(itemSummary, true);
  }

  public updateItem(itemToUpdate: Item) {
    return this.itemApiService.updateItem(itemToUpdate).pipe(
      tap(() => this.itemData$.next(true))
    );
  }

  public setNewItemState() {
    this.confirmingDelete = false;
    this.isDeleted = false;
    this.isItemInfoFormEnabled = true;
    this.newItem = true;
     this.addingToItem = true;
    this.isNewCatalogItemSearch = false;
    this.expandCollapseEditService.isCardBeingEdited = false;
    this.expandCollapseEditService.conflictDetails = [];
  }

  public getItemSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.itemApiService.getItemSearchResultsAndAggregations(searchInput);
  }

  public getItemCommodityResults(searchText: string): Observable<Array<any>> {
    return this.itemApiService.getItemCommodityResults(searchText);
  }

  public getItemProductGroupResults(searchText: string): Observable<Array<any>> {
    return this.itemApiService.getItemProductGroupResults(searchText);
  }

  public getItemProductSubstituteGroupResults(searchText: string): Observable<Array<any>> {
    return this.itemApiService.getItemProductSubstituteGroupResults(searchText);
  }

  public getItemDetails(id: string) {
    return this.itemApiService.getItemDetails(id);
  }

  public resetStates() {
    this.confirmingDelete = false;
    this.newItem = false;
    this.isDeleted = false;
    this.isItemInfoFormEnabled = false;
    this.expandCollapseEditService.isCardBeingEdited = false;
    this.expandCollapseEditService.conflictDetails = [];
  }

  get initialItem(): Item {
    return this._initialItem;
  }

  get selectedItem(): Item {
    return this._selectedItem;
  }

  set selectedItem(value: Item) {
    this._selectedItem = value;
    this._initialItem = this.utilService.deepCopy(value);
  }

  public getItemUpdateRequest(itemToUpdate: Item): ItemUpdateRequest {
    const request: ItemUpdateRequest = new ItemUpdateRequest();
    request.initialItem = this._initialItem;
    request.updatedItem = itemToUpdate;
    return request;
  }

  public getProvisionalEPI(manufacturerName: string, manufacturerPartNumber: string ){
    return this.itemApiService.getProvisionalEPI(manufacturerName, manufacturerPartNumber);
  }

  public getAllHistoryRecords(changedRecordId: string){
    return this.itemApiService.getAllHistoryRecords(changedRecordId);
  }

  public findMmcItems(manufacturerName: string, manufacturerPartNumber: string, ndc: string){
    return this.itemApiService.findMmcItems(manufacturerName, manufacturerPartNumber, ndc);
  }

  public findExistingItems(manufacturerName: string, manufacturerPartNumber: string, ndc: string): Observable<Array<SuggestedItem>> {
    return this.itemApiService.findExistingItems(manufacturerName, manufacturerPartNumber, ndc);
  }

  public updateBasicProductInformation(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.itemApiService.updateBasicProductInformation(itemUpdateRequest);
  }

  public updateDescriptiveAttributes(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.itemApiService.updateDescriptiveAttributes(itemUpdateRequest);
  }

  public updateClinicalAttributes(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.itemApiService.updateClinicalAttributes(itemUpdateRequest);
  }

  public updatePackagingAttributes(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.itemApiService.updatePackagingAttributes(itemUpdateRequest);
  }

  public updateProductDocumentation(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.itemApiService.updateProductDocumentation(itemUpdateRequest);
  }

  public createNewPackagingRecord(): PackagingDetail {
    const packaging: PackagingDetail = new PackagingDetail();
    packaging.packageUnit = 'EA';
    packaging.packageUnitText = 'Each';
    packaging.packageQuantity = 1;
    packaging.packageUnitDescription = 'Each of 1';
    return packaging;
  }

  public applyFieldEditsToItem(item: Item): void {
    item.enterpriseProductIdentifier = this.safeToUpperCase(this.safeTrim(item.enterpriseProductIdentifier));
    item.manufacturerCatalogNumber = this.safeToUpperCase(this.safeTrim(item.manufacturerCatalogNumber));

    if (!this.utilService.isArrayNullOrEmpty(item.secondaryProductIdentifiers)) {
      item.secondaryProductIdentifiers.forEach((identifier) => {
        identifier.identifier = this.safeToUpperCase(this.safeTrim(identifier.identifier));
        identifier.identifierType = this.safeToUpperCase(this.safeTrim(identifier.identifierType));
      });
    }

    item.productUrl = this.safeTrim(item.productUrl);
    item.productNoun = this.safeTrim(item.productNoun);
    item.unspscSegment = this.safeTrim(item.unspscSegment);
    item.unspscFamily = this.safeTrim(item.unspscFamily);
    item.unspscClass = this.safeTrim(item.unspscClass);
    item.unspscCommodity = this.safeTrim(item.unspscCommodity);

    if (!this.utilService.isArrayNullOrEmpty(item.packaging)) {
      item.packaging.forEach((pkg) => {
        pkg.enterprisePackageIdentifier = this.safeTrim(pkg.enterprisePackageIdentifier);
        pkg.gtin = this.safeTrim(pkg.gtin);
        this.safeStringArrayTrim(pkg.nsn);
        this.safeStringArrayTrimAndUppercase(pkg.otherPackageIdentifiers);
        this.safeStringArrayTrimAndUppercase(pkg.barcodes);
        pkg.gudidIdentifierType = this.safeTrim(pkg.gudidIdentifierType);
        pkg.packageUnit = this.safeTrim(pkg.packageUnit);
        pkg.packageUnitText = this.safeTrim(pkg.packageUnitText);
        pkg.packCubeUomCd = this.safeTrim(pkg.packCubeUomCd);
        pkg.packGrossWeightUomCd = this.safeTrim(pkg.packGrossWeightUomCd);
        pkg.packHeightUomCd = this.safeTrim(pkg.packHeightUomCd);
        pkg.packWidthUomCd = this.safeTrim(pkg.packWidthUomCd);
        pkg.packLengthUomCd = this.safeTrim(pkg.packLengthUomCd);
      });
    }

    item.productType = this.safeTrim(item.productType);
    item.sterileNonsterile = this.safeTrim(item.sterileNonsterile);
    item.hazardCode = this.safeTrim(item.hazardCode);
    item.latexCode = this.safeTrim(item.latexCode);
    item.disposableReusable = this.safeTrim(item.disposableReusable);
    this.safeStringArrayTrim(item.productProperties);
    this.safeStringArrayTrim(item.locations);
    this.safeStringArrayTrim(item.miscellaneous);

    item.hcpcsCode = this.safeToUpperCase(this.safeTrim(item.hcpcsCode));
  }

  public validatePackageQuantities(item: Item): string | null {
    let validationErrorMessage: string = null;
    if (!this.utilService.isNullOrUndefined(item)) {
      const packagingRowCount: number = item.packaging.length;
      if (packagingRowCount === 0) {
        return;
      }

      for (let i: number = 1; i < packagingRowCount; i++) {
        const lowerPackaging: PackagingDetail = item.packaging[i - 1];
        const lowerQty: number = lowerPackaging.packageQuantity;
        const lowerUnit: string = lowerPackaging.packageUnitText;
        const currentPackaging: PackagingDetail = item.packaging[i];
        const currentQty: number = currentPackaging.packageQuantity;
        const currentUnit: string = currentPackaging.packageUnitText;

        if (((currentQty % lowerQty) !== 0) || (currentQty <= lowerQty)) {
          const currentPackaging: string = currentUnit + ' of ' + currentQty;
          const previousLevelPackaging: string = lowerUnit + ' of ' + lowerQty;

          validationErrorMessage = 'Packaging Quantity for ' + currentPackaging +
            ' must be larger and evenly divisible by previous level packaging quantity for ' +
            previousLevelPackaging;

          break;
        }
      }
    }
      return validationErrorMessage;

  }

  public cancelEditing(): void {
    this._selectedItem = this.utilService.deepCopy(this._initialItem);
  }

  private safeTrim(str: string): string {
    if (!this.utilService.isNullOrEmpty(str)) {
      str = str.trim();
    }
    return str;
  }

  private safeToUpperCase(str: string): string {
    if (!this.utilService.isNullOrEmpty(str)) {
      str = str.toUpperCase();
    }
    return str;
  }

  private safeStringArrayTrim(strArray: Array<string>): void {
    if (!this.utilService.isNullOrEmpty(strArray)) {
      for (let i = 0; i < strArray.length; i++) {
        if (!this.utilService.isNullOrEmpty(strArray[i])) {
          strArray[i] = strArray[i].trim();
        }
      }
    }
  }

  private safeStringArrayTrimAndUppercase(strArray: Array<string>) {
    if (!this.utilService.isNullOrEmpty(strArray)) {
      for (let i = 0; i < strArray.length; i++) {
        if (!this.utilService.isNullOrEmpty(strArray[i])) {
          strArray[i] = strArray[i].trim().toUpperCase();
        }
      }
    }
  }

  public getNomenclatureList(): Observable<Array<NomenclatureRef>> {
    return this.itemApiService.getNomenclatureList();
  }

  public updateEquipmentAttributes(itemUpdateRequest: ItemUpdateRequest): Observable<ItemUpdateResult> {
    return this.itemApiService. updateEquipmentAttributes(itemUpdateRequest);
  }

  public reloadNomenclatureList() {
    this.getNomenclatureList().pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      this.isLoadingNomenclatures = true;
      this.nomenclatureRefs = response;

      this.nomenclatureList = [];
      for (let i: number = 0; i < response.length; i++) {
        const record: NomenclatureRef = response[i];

        this.nomenclatureList.push({
          text: record.nomenclatureCode + ' - ' + record.nomenclatureText + ' - ' + record.managedByNodeRef.name,
          value: record.id
        });
      }

      this.isLoadingNomenclatures = false;
    },
      error => {
        this.isLoadingNomenclatures = false;
      });
  }

}
