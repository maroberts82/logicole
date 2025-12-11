import {AfterContentChecked, Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AuthoritativeAssemblage} from '../../models/authoritative-assemblage.model';
import {AssemblageItem} from '../../models/assemblage-item.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Subject} from 'rxjs';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {AuthoritativeAssemblageProduct} from '../../models/authoritative-assemblage-product.model';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {UtilService} from '../../../../services/util.service';
import {AuthoritativeAssemblageStagingApiService} from '../../services/authoritative-assemblage-staging-api.service';

@Component({
  selector: 'lc-authoritative-assemblages-additional-details',
  templateUrl: './authoritative-assemblages-additional-details.component.html'
})
export class AuthoritativeAssemblagesAdditionalDetailsComponent implements OnInit, OnDestroy, AfterContentChecked {
  @Input() public authoritativeAssemblage: AuthoritativeAssemblage;
  @Input() public isNew: boolean;
  @Input() public isStage: boolean;
  public authoritativeAssemblageProduct: AuthoritativeAssemblageProduct;
  public itemCollapsed: boolean = false;
  public areResultsLoading: boolean = false;
  public loadProducts: boolean = false;
  public fromTemplate: boolean = false;

  @ViewChild('assemblageItemSearchWrapper')
  public authoritativeAssemblageProductSearchWrapperComponent: LcDataWrapperComponent;
  public authoritativeAssemblageProductSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'authoritativeAssemblageProductSearchWrapper',
    title: 'Authoritative Assemblage Product Selection',
    showRefresh: false,
    dataFields: [
      {name: 'productIdentifier', label: 'Product Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'allowanceQuantity', label: 'Allowance Quantity', filterable: true, sortable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Product Identifier',
          fieldName: 'productIdentifier',
        },
        {
          header: 'Allowance Quantity',
          fieldName: 'allowanceQuantity'
        }
      ],
      generateHeaders: true,
      fileName: 'authoritativeAssemblageProducts',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 5
    }
  };
  public assemblageItemSearchPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(
    public assemblageService: AssemblageService,
    private assemblageApiService: AssemblageApiService,
    private authoritativeAssemblageStagingApiService: AuthoritativeAssemblageStagingApiService,
    private navigationService: StateNavigationService,
    public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.isNew) {
      if (this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries.length === 0) {
        this.getSearchResultsAndAggregationsForStaging();
      } else {
        this.loadProducts = true;
      }
    } else {
        if (this.isStage) {
          this.getSearchResultsAndAggregationsForStaging();
        } else {
          this.getSearchResultsAndAggregations();
        }
    }
  }

  public ngAfterContentChecked(): void {
    if (this.authoritativeAssemblageProductSearchWrapperComponent && this.loadProducts) {
      this.authoritativeAssemblageProductSearchWrapperComponent.populateDataList(this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries);
      this.loadProducts = false;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getSearchResultsAndAggregations(): void {
    this.areResultsLoading = true;
    this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries = [];
    this.assemblageApiService.getAuthoritativeAssemblageProductsById(this.authoritativeAssemblage.id)
      .pipe(
        finalize(() => {
          this.areResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  public getSearchResultsAndAggregationsForStaging(): void {
    this.areResultsLoading = true;
    this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries = [];
    this.authoritativeAssemblageStagingApiService.getAuthoritativeAssemblageProductsInStageByIdIn(this.authoritativeAssemblage.id)
      .pipe(
        finalize(() => {
          this.areResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  public assemblageItemSearchAllDataUpdated(data: any): void {
    this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries = data.length ? data : [];
  }

  public assemblageItemSearchDataDisplayUpdated(data: any): void {
    this.assemblageService.displayedAuthoritativeAssemblageProductSearchSummaries = data.length ? data : [];
  }

  public rowSelected(r: AuthoritativeAssemblageProduct) {
    if (this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries.indexOf(r) !== -1) {
      this.authoritativeAssemblageProduct = r;
    }
  }

  public trackActiveSectionSummary(index: number, assemblageItem: AssemblageItem) {
    return assemblageItem.id;
  }

  private processSearchResponse(response) {
    const authoritativeAssemblageProducts = response;
    for (let i = 0; i < authoritativeAssemblageProducts.length; i++) {
      if (this.fromTemplate) {
        authoritativeAssemblageProducts[i].id = '';
      }
      this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries[i] = new AuthoritativeAssemblageProduct(authoritativeAssemblageProducts[i]);
    }
    if (this.authoritativeAssemblageProductSearchWrapperComponent) {
      this.authoritativeAssemblageProductSearchWrapperComponent.populateDataList(this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries);
    }
    this.areResultsLoading = false;
    this.authoritativeAssemblage.itemCount = (this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries.length).toString();
    this.authoritativeAssemblage.criticalItemsCount = (this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries
      .filter(p => p.criticalRef.criticalCode != null && p.criticalRef.criticalCode.length > 0).length).toString();
  }

  public addNewItem() {
    this.navigationService.navigateToState(RouteAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_ITEM_NEW);
  }

  public removeItem(index) {
    const currentIndex = this.authoritativeAssemblageProductSearchWrapperSettings.paginationSettings.itemsPerPage *
      (this.authoritativeAssemblageProductSearchWrapperComponent.currentPageNumber - 1) + index;
    this.assemblageService.displayedAuthoritativeAssemblageProductSearchSummaries.splice(index, 1);
    this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries.splice(currentIndex, 1);
    this.authoritativeAssemblageProduct = null;
    if (this.authoritativeAssemblageProductSearchWrapperComponent) {
      this.authoritativeAssemblageProductSearchWrapperComponent.populateDataList(this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries);
    }
  }

  public editItem(index) {
    this.navigationService.navigateToStateWithDataParameters(
      RouteAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_ITEM_NEW,
      {'product': this.assemblageService.displayedAuthoritativeAssemblageProductSearchSummaries[index],
      'isEdit': true});
  }

}
