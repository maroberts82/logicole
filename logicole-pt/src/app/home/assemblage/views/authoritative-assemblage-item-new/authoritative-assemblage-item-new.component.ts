import {Component, OnInit, OnDestroy, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {AssemblageService} from '../../services/assemblage.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {UtilService} from '../../../../services/util.service';
import {AuthoritativeAssemblageProduct} from '../../models/authoritative-assemblage-product.model';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {ItemSummary} from '../../../catalog/item-management/models/item-summary.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {ItemService} from '../../../catalog/item-management/services/item.service';
import {TextValue} from '../../../../models/text-value.model';
import {CriticalCode} from '../../models/critical-code.model';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'lc-authoritative-assemblage-item-new',
  templateUrl: './authoritative-assemblage-item-new.component.html'
})
export class AuthoritativeAssemblageItemNewComponent implements OnInit, OnDestroy {
  private transitionParams: any;
  public authoritativeAssemblageProduct: AuthoritativeAssemblageProduct;
  public searchButtonClicked: boolean = false;
  public searchInput: string = '';
  public areItemResultsLoading: boolean = false;
  public minQuantityValue: number = 1;
  public maxQuantityValue: number = 9999999999;
  public criticalCode: CriticalCode[];
  public criticalCodeOptions: TextValue[] = [];
  public criticalCodeLookupMap: Map<string, string> = new Map<string, string>();
  public product: AuthoritativeAssemblageProduct;
  public isEdit: boolean = false;

  @ViewChild('itemSearchWrapper')
  public itemSearchWrapperComponent: LcDataWrapperComponent;
  public itemSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'itemSearchWrapper',
    title: 'Items',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {name: 'enterpriseProductIdentifier', label: 'Enterprise Item Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'longItemDescription', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturerCatalogNumber', label: 'Manufacturer Catalog Number', filterable: true, sortable: true, exportable: true},
      {name: 'ndc', label: 'NDC', filterable: true, sortable: true, exportable: true},
      {name: 'productGroup', label: 'Related Products', filterable: true, sortable: true, exportable: true},
      {name: 'productSubstituteGroup', label: 'Equivalent Products', filterable: true, sortable: true, exportable: true},
      {name: 'commodityType', label: 'Commodity Type', filterable: true, sortable: true, exportable: true},
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Enterprise Item Identifier',
          fieldName: 'enterpriseProductIdentifier'
        },
        {
          header: 'Description',
          fieldName: 'longItemDescription'
        },
        {
          header: 'Manufacturer',
          fieldName: 'manufacturer'
        },
        {
          header: 'Manufacturer Catalog Number',
          fieldName: 'manufacturerCatalogNumber'
        },
        {
          header: 'NDC',
          fieldName: 'ndc'
        },
        {
          header: 'Related Products',
          fieldName: 'productGroup'
        },
        {
          header: 'Equivalent Products',
          fieldName: 'productSubstituteGroup'
        },
        {
          header: 'Commodity Type',
          fieldName: 'commodityType'
        },
      ],
      generateHeaders: true,
      fileName: 'catalogItems',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 5
    }
  };
  public itemSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private navigationService: StateNavigationService,
              private assemblageLookupApiService: AssemblageLookupApiService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public itemService: ItemService,
              public assemblageService: AssemblageService,
              private transition: Transition) {
  }

  public ngOnInit() {
    this.transitionParams = this.transition.params();
    this.authoritativeAssemblageProduct = this.transitionParams.product;
    this.isEdit = this.transitionParams.isEdit;

    this.loadCriticalCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public executeSearch(search?: string): void {
    this.searchInput = search;
    if (!this.utilService.isStringNullOrEmpty(this.searchInput)) {
      this.searchButtonClicked = true;
      this.getItemSearchResultsAndAggregations();
    } else {
      this.notificationService.warningMsg('Please enter a valid search');
    }
  }

  public getItemSearchResultsAndAggregations(): void {
    if (this.searchInput !== '') {
      const searchCriteria: SearchCriterion[] = [];
      this.areItemResultsLoading = true;
      this.itemService.allItemSearchSummaries = [];
      this.itemService.getItemSearchResultsAndAggregations(
        this.searchInput,
        searchCriteria)
        .pipe(
          finalize(() => {
            this.areItemResultsLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
            this.processSearchResponse(response);
          }
        );
    }
  }

  private processSearchResponse(response) {
    const itemSummaries = response.results;
    for (let i = 0; i < itemSummaries.length; i++) {
      this.itemService.allItemSearchSummaries[i] = new ItemSummary(itemSummaries[i]);
    }
    this.itemSearchWrapperComponent.populateDataList(this.itemService.allItemSearchSummaries);
    this.areItemResultsLoading = false;
  }

  public itemSearchAllDataUpdated(data: any): void {
    this.itemService.allItemSearchSummaries = data.length ? data : [];
  }

  public itemSearchDataDisplayUpdated(data: any): void {
    this.itemService.displayedItemSearchSummaries = data.length ? data : [];
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = '';
  }

  public trackActiveSectionSummary(index: number, itemSearchSummary: ItemSummary) {
    return itemSearchSummary.enterpriseProductIdentifier;
  }

  public cancelNewAuthoritativeAssemblageItem(): void {
    this.navigationService.navigateToState(RouteAssemblageConstants.EDIT_STAGING_RECORD);
  }

  public rowSelected(i: ItemSummary) {
    this.authoritativeAssemblageProduct = new AuthoritativeAssemblageProduct();
    this.authoritativeAssemblageProduct.productIdentifier = i.enterpriseProductIdentifier;
  }

  public onSaveItem(): void {
    const valid = this.isValid();
    if (valid) {
      this.authoritativeAssemblageProduct.criticalRef.id = this.criticalCodeLookupMap.get(this.authoritativeAssemblageProduct.criticalRef.criticalCode);
      if (this.isEdit) {
        const index = this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries.findIndex(
          (product) => product.productIdentifier === this.authoritativeAssemblageProduct.productIdentifier);
        this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries[index] = this.authoritativeAssemblageProduct;
      } else {
        this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries.push(this.authoritativeAssemblageProduct);

      }
      this.navigationService.navigateToState(RouteAssemblageConstants.EDIT_STAGING_RECORD);
    }
  }

  private isValid() {
    let valid = true;
    if (!this.utilService.isNullOrEmpty(this.authoritativeAssemblageProduct.criticalQuantity) && +this.authoritativeAssemblageProduct.criticalQuantity < 1 ) {
      this.notificationService.errorMsg('Invalid Critical Code Quantity. Critical Code Quantity cannot be less than 1.');
      valid = false;
    }
    if (+this.authoritativeAssemblageProduct.criticalQuantity > +this.authoritativeAssemblageProduct.allowanceQuantity) {
      this.notificationService.errorMsg('Invalid Critical Code Quantity. Critical Code Quantity cannot be greater than Allowance Quantity.');
      valid = false;
    }
    if (!this.utilService.isNullOrEmpty(this.authoritativeAssemblageProduct.criticalQuantity) && this.utilService.isNullOrEmpty(this.authoritativeAssemblageProduct.criticalRef.criticalCode)) {
      this.notificationService.errorMsg('If a Critical Code Quantity is entered, a Critical Code is required.');
      valid = false;
    }
    if (this.utilService.isNullOrEmpty(this.authoritativeAssemblageProduct.criticalQuantity) && !this.utilService.isNullOrEmpty(this.authoritativeAssemblageProduct.criticalRef.criticalCode)) {
      this.notificationService.errorMsg('If a Critical Code is entered, a Critical Code Quantity is required.');
      valid = false;
    }
    return valid;
  }

  public loadCriticalCodes() {
    this.assemblageLookupApiService.getCriticalCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((criticalCode: Array<CriticalCode>) => {
        if (criticalCode) {
          this.criticalCode = this.utilService.sortByName(criticalCode, 'code');
          this.criticalCodeOptions = this.criticalCode.map(cc => {
            this.criticalCodeLookupMap.set(cc.code, cc.id);
            return {
              text: cc.code + ' - ' + cc.description,
              value: cc.code
            };
          });
        }
      });
  }

}
