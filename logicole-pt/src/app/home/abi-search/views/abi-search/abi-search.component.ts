import {AfterContentChecked, Component, OnDestroy, Renderer2, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent, LcSearchFiltersComponent} from '@lc-common-components';
import {AbiProduct} from '../../models/abi-product';
import {MessageBoxConfiguration, MessageBoxIcon, Product} from '@lc-app-models';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {AbiSecondarySearchService} from '../../services/abi-secondary-search.service';
import {AbiService} from '../../services/abi.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {TaxonomyService} from '../../services/taxonomy.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-abi-search',
  templateUrl: './abi-search.component.html'
})
export class AbiSearchComponent implements AfterContentChecked, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public usingScannerInput: boolean = false;
  public STANDARD_INPUT: string = 'Keyboard';
  public SCANNER_INPUT: string = 'Scanner';
  public inputTypeButtonText: string = this.STANDARD_INPUT;
  public isDoingSecondarySearch: boolean = false;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'abiSearchWrapper',
    filterSettings: {
      fields: ['longItemDescription', 'enterpriseProductIdentifier', 'manufacturer', 'manufacturerCatalogNumber', 'ndc', 'commonModel', 'productStatus'],
      placeholder: 'Filter ABi Products'
    },
    sortSettings: {
      sortFields: [
        {label: 'Long Item Description', name: 'longItemDescription'},
        {label: 'Enterprise Product Identifier', name: 'enterpriseProductIdentifier'},
        {label: 'Manufacturer', name: 'manufacturer'},
        {label: 'Manufacturer Catalog Number', name: 'manufacturerCatalogNumber'},
        {label: 'National Drug Code (NDC)', name: 'ndc'},
        {label: 'Common Model', name: 'commonModel'},
        {label: 'Product Status', name: 'productStatus'},
        {label: 'Related Site Records', name: 'siteCount'},
        {label: 'Site Equipment', name: 'equipmentCount'},
        {label: 'Related Products', name: 'productGroup'},
        {label: 'Equivalent Products', name: 'productSubstituteGroup'},
        {label: 'Preferred Product', name: 'isPreferredProduct'}
      ],
      defaultSortField: 'isPreferredProduct',
      sortDirection: '-'
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    headerButtons: [
      {
        text: 'Compare',
        actionId: 'compare',
        icon: 'fa-compress-arrows-alt',
        tooltipSettings: {
          text: 'Compare ABi selections',
          placement: 'top',
          ariaLabel: 'Compare A B I selections'
        }
      },
      {
        text: 'View',
        actionId: 'view',
        icon: 'fa-eye',
        tooltipSettings: {
          text: 'View ABi selections',
          placement: 'top',
          ariaLabel: 'View A B I selections'
        }
      }
    ],
    exportSettings: {
      columns: [
        {
          header: 'Long Item Description',
          fieldName: 'longItemDescription'
        },
        {
          header: 'Enterprise Product Identifier',
          fieldName: 'enterpriseProductIdentifier'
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
          header: 'National Drug Code (NDC)',
          fieldName: 'ndc'
        },
        {
          header: 'Common Model',
          fieldName: 'commonModel'
        },
        {
          header: 'Product Status',
          fieldName: 'productStatus'
        },
        {
          header: 'Related Site Records',
          fieldName: 'siteCount'
        },
        {
          header: 'Site Equipment',
          fieldName: 'equipmentCount'
        },
        {
          header: 'Related Products',
          fieldName: 'relatedProductsLink'
        },
        {
          header: 'Equivalent Products',
          fieldName: 'equivalentProductsLink'
        },
        {
          header: 'Preferred Product',
          fieldName: 'isPreferredProduct'
        }
      ],
      fileName: 'abiSearchResults',
      generateHeaders: true,
      exportAsExcelCsv: true,
    }
  };
  public SELECTED_ROW_CLASS = 'ag-row-selected';
  public searchInput: string = '';
  public searchButtonClicked: boolean;

  public searchResults: Array<AbiProduct> = [];
  public selectedRows: Array<AbiProduct> = [];
  public aggregations: any;
  public searchCategories: Array<any> = [
    {
      displayLabel: 'Product Line',
      aggregationIdentifiers: ['commodityTypes'],
      elasticSearchFieldNames: ['commodityType'],
      initializeAsCollapsed: false,
      topLevelInitialCategoryOptions$: this.taxonomyService.getCommodityTypes()
    },
    {
      displayLabel: 'Product Category',
      aggregationIdentifiers: ['unspscSegments', 'unspscFamilies', 'unspscClasses', 'unspscCommodities'],
      elasticSearchFieldNames: ['unspscSegment', 'unspscFamily', 'unspscClass', 'unspscCommodity'],
      initializeAsCollapsed: false,
      topLevelInitialCategoryOptions$: this.taxonomyService.getUnspscSegments()
    },
    {
      displayLabel: 'Product Type',
      aggregationIdentifiers: ['productNouns', 'productTypes'],
      elasticSearchFieldNames: ['productNoun', 'productType'],
      initializeAsCollapsed: false,
      topLevelInitialCategoryOptions$: this.taxonomyService.getProductNouns()
    }
  ];
  public searchFacets: Array<any> = [
    {
      config: {
        displayLabel: 'Manufacturer',
        aggregationIdentifier: 'manufacturers',
        elasticSearchFieldName: 'manufacturer',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Product Composition',
        aggregationIdentifier: 'productCompositions',
        elasticSearchFieldName: 'productComposition',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Trademark/Brandname',
        aggregationIdentifier: 'trademarkBrandnamess',
        elasticSearchFieldName: 'trademarkBrandnames',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Age',
        aggregationIdentifier: 'ages',
        elasticSearchFieldName: 'age',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Gender',
        aggregationIdentifier: 'genders',
        elasticSearchFieldName: 'gender',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Size/Shape',
        aggregationIdentifier: 'sizeShapes',
        elasticSearchFieldName: 'sizeShape',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Color',
        aggregationIdentifier: 'colors',
        elasticSearchFieldName: 'color',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Flavor',
        aggregationIdentifier: 'flavors',
        elasticSearchFieldName: 'flavor',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Fragrance',
        aggregationIdentifier: 'fragrances',
        elasticSearchFieldName: 'fragrance',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Sterile/Nonsterile',
        aggregationIdentifier: 'sterileNonsteriles',
        elasticSearchFieldName: 'sterileNonsterile',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Latex Code',
        aggregationIdentifier: 'latexCodes',
        elasticSearchFieldName: 'latexCode',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Implant',
        aggregationIdentifier: 'implants',
        elasticSearchFieldName: 'implant',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Disposeable/Reuseable',
        aggregationIdentifier: 'disposibleReuseables',
        elasticSearchFieldName: 'disposibleReuseable',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Diameter',
        aggregationIdentifier: 'diameters',
        elasticSearchFieldName: 'diameter',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Volume',
        aggregationIdentifier: 'volumes',
        elasticSearchFieldName: 'volume',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Weight',
        aggregationIdentifier: 'weights',
        elasticSearchFieldName: 'weight',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Length/Width/Height',
        aggregationIdentifier: 'lengthWidthHeights',
        elasticSearchFieldName: 'lengthWidthHeight',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Length/Width/Height2',
        aggregationIdentifier: 'lengthWidthHeight2s',
        elasticSearchFieldName: 'lengthWidthHeight2',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Product Properties',
        aggregationIdentifier: 'productPropertiess',
        elasticSearchFieldName: 'productProperties',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Locations',
        aggregationIdentifier: 'locationss',
        elasticSearchFieldName: 'locations',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Miscellaneous',
        aggregationIdentifier: 'miscellaneouses',
        elasticSearchFieldName: 'miscellaneous',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Device Class',
        aggregationIdentifier: 'deviceClasses',
        elasticSearchFieldName: 'deviceClassText',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Device',
        aggregationIdentifier: 'devices',
        elasticSearchFieldName: 'deviceText',
        initializeAsCollapsed: true,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'UNSPSC Segment',
        aggregationIdentifier: 'unspscSegments',
        elasticSearchFieldName: 'unspscSegment',
        initializeAsCollapsed: true,
        isDisplayed: false
      }
    },
    {
      config: {
        displayLabel: 'UNSPSC Family',
        aggregationIdentifier: 'unspscFamilies',
        elasticSearchFieldName: 'unspscFamily',
        initializeAsCollapsed: true,
        isDisplayed: false
      }
    },
    {
      config: {
        displayLabel: 'UNSPSC Class',
        aggregationIdentifier: 'unspscClasses',
        elasticSearchFieldName: 'unspscClass',
        initializeAsCollapsed: true,
        isDisplayed: false
      }
    },
    {
      config: {
        displayLabel: 'UNSPSC Commodity',
        aggregationIdentifier: 'unspscCommodities',
        elasticSearchFieldName: 'unspscCommodity',
        initializeAsCollapsed: true,
        isDisplayed: false
      }
    },
    {
      config: {
        displayLabel: 'Product Noun',
        aggregationIdentifier: 'productNouns',
        elasticSearchFieldName: 'productNoun',
        initializeAsCollapsed: true,
        isDisplayed: false
      }
    },
    {
      config: {
        displayLabel: 'Product Type',
        aggregationIdentifier: 'productTypes',
        elasticSearchFieldName: 'productType',
        initializeAsCollapsed: true,
        isDisplayed: false
      }
    },
    {
      config: {
        displayLabel: 'Commodity Type',
        aggregationIdentifier: 'commodityTypes',
        elasticSearchFieldName: 'commodityType',
        initializeAsCollapsed: true,
        isDisplayed: false
      }
    }
  ];
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;

  public maxResultsMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    useAnimation: true,
    allowEscapeToClose: true,
    icon: MessageBoxIcon.informationIcon,
  };

  @ViewChild('maxResultsMessageBox', { static: true})
  public maxResultsMessageBox: LcMessageBoxComponent;

  @ViewChild(LcSearchFiltersComponent, { static: true })
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild(LcDataWrapperComponent, { static: true })
  public altTableWrapperComponent: LcDataWrapperComponent;

  public maxRecordCount: number = 250;
  public totalRecordCount: number;
  public maxRecordInfoMessage: string;

  constructor(private abiProductSelectionService: AbiProductSelectionService,
              private abiSecondarySearchService: AbiSecondarySearchService, private abiService: AbiService,
              private logger: LoggerService, private navigationService: StateNavigationService,
              private notificationService: NotificationService, private renderer: Renderer2,
              public sidePanelService: SidePanelService, private taxonomyService: TaxonomyService) {
  }

  public ngAfterContentChecked(): void {
    if (this.abiSecondarySearchService.abiProduct) {
      this.executeSecondarySearch(this.abiSecondarySearchService.fields, this.abiSecondarySearchService.abiProduct);
      this.abiSecondarySearchService.abiProduct = null;
      this.abiSecondarySearchService.fields = null;
    }
  }

  public executeSecondarySearch(fields: Array<string>, abiProduct: Product): void {
    // clear any previous search criteria
    this.searchInput = '';
    this.searchFiltersComponent.submitSecondarySearch(fields, abiProduct);
    this.getAbiRecords('AND');
  }

  public scannerCleanup(): void {
    this.isDoingSecondarySearch = false;
    this.clearSearchInput();
  }

  public executeSearch(): void {
    if (this.usingScannerInput) {
      // toggle back to keyboard mode but don't clean up
      this.toggleInputType(false);
      if (this.searchInput) {
        const barcodeString: string = this.searchInput;
        this.abiService.processBarcodeSearchString(barcodeString)
          .pipe(takeUntil(this.destroy$))
          .subscribe(response => {
            this.searchInput = response;
            this.doSearch();
        }, error => {
          this.logger.error(JSON.stringify(error));
          // we get here when searchInput is non-numeric, go ahead and do a normal search
          this.doSearch();
        });
      } else {
        // this.searchInput is null or empty string, go ahead and do a normal search
        this.doSearch();
      }
    } else {
      // in Keyboard mode, so do search as usual without processing barcode searchInput
      this.doSearch();
    }
  }

  public doSearch(): void {
    this.logger.debug('executeSearch');
    this.selectedRows = [];
    this.resetSearchFilters();
    this.getAbiRecords('AND');
  }

  public getAbiRecords(searchOperator: string): void {
    this.totalRecordCount = 0;
    this.abiProductSelectionService.pageNumber = 1;
    const filters = this.searchFiltersComponent.buildFilters();
    const searchWithinResults = this.searchFiltersComponent.searchWithinResultsKeywords;

    const trueSearchExecuted = !!this.searchInput || filters.length > 0 || searchWithinResults.length > 0;

    this.abiService.getAbiProducts(this.searchInput, filters, searchWithinResults, searchOperator)
      .pipe(takeUntil(this.destroy$))
      .subscribe(results => {
          this.searchButtonClicked = true;
          if (results) {
            this.parseAbiProductSummaryResults(results);

            this.parseSummaryAbiProductAggregations(results);

            if (this.searchResults.length === 0 && trueSearchExecuted) {
              if (this.searchInput === '') {
                this.logger.debug('No results were found.');
                this.notificationService.warningMsg('No results were found.');
              } else {
                // if we just did an AND search and searchInput contains more than one value, then do an OR search
                if (searchOperator === 'AND' && this.searchInput.split(' ').length > 1) {
                  this.promptForAlternateSearch();
                } else {
                  this.notificationService.warningMsg(`We found 0 results for ${this.searchInput}. Try using
                  different search terms and/or use the filters on the side panel to narrow in on your results.`);
                }
              }
            }
          } else {
            this.logger.debug('no response yet');
          }
        },
        error => {
          this.logger.error(JSON.stringify(error));
          this.notificationService.errorMsg('An error occurred while performing search.');
        }
      );
  }

  private parseSummaryAbiProductAggregations(abiSearchResults): void {
    if (abiSearchResults && abiSearchResults.aggregations) {
      this.aggregations = abiSearchResults.aggregations;
    } else {
      this.logger.warn('Warning: No aggregations returned');
      this.aggregations = {};
    }
    this.searchFiltersComponent.updateSearchFilters(this.aggregations, this.searchResults.length);
  }

  private parseAbiProductSummaryResults(abiSearchResults): void {
    this.searchResults = [];

    if (abiSearchResults && abiSearchResults.total) {
      this.totalRecordCount = abiSearchResults.total;
      if (this.totalRecordCount > this.maxRecordCount) {
        this.maxRecordInfoMessage = `${this.totalRecordCount} items found. Only ${this.maxRecordCount} items have been returned. Please refine your search.`;
        this.maxResultsMessageBox.showDialog();
      }
    }

    if (abiSearchResults && abiSearchResults.hits.fields) {
      this.searchResults = abiSearchResults.hits.fields;
      this.altTableWrapperComponent.populateDataList(this.searchResults);
    } else {
      this.logger.warn('Warning: No ES data returned');
    }
  }

  private promptForAlternateSearch(): void {
    this.messageBox.showDialog();
  }

  public searchFacetsUpdated(): void {
    this.logger.debug('searchFacetsUpdated');
    this.getAbiRecords('AND');
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public clearSearchInput(): void {
    this.logger.debug('clearSearchInput');
    this.searchButtonClicked = false;
    this.searchInput = '';
    this.totalRecordCount = 0;
    this.searchResults = [];
    this.aggregations = [];
    this.resetSearchFilters();
  }

  public compareSelectedRecords(): void {
    this.logger.debug('compareSelectedRecords');
    const productList = this.selectedRows;
    if (productList.length < 2) {
      this.notificationService.errorMsg('You must choose at least two products to compare. Please click a row to select it.');
    } else if (productList.length > 3) {
      this.notificationService.errorMsg('You can only compare up to three products.');
    } else {
      this.abiProductSelectionService.products = productList;
      this.navigationService.navigateToState(RouteConstants.ABI_PRODUCT_COMPARISON);
    }
  }

  public viewSelectedRecords(): void {
    this.abiProductSelectionService.pageNumber = 1;
    const selectedAbiProducts = this.selectedRows;
    if (selectedAbiProducts.length) {
      this.abiProductSelectionService.products = selectedAbiProducts;
      this.abiProductSelectionService.paginationProducts = selectedAbiProducts;
      this.navigationService.navigateToState(RouteConstants.ABI_PRODUCT_DETAILS);
    } else {
      this.notificationService.errorMsg('No Abi products selected. Please click a row to select it.');
    }
  }

  public messageButtonClicked(value: string): void {
    if (value === 'Yes') {
      this.getAbiRecords('OR');
    }
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  public viewRelatedSiteRecords(abiProduct: AbiProduct): void {
    if (abiProduct) {
      this.abiProductSelectionService.products = [abiProduct];
      this.navigationService.navigateToState(RouteConstants.ABI_RELATED_SITE_RECORDS);
    } else {
      this.notificationService.errorMsg('You must choose a product before viewing related site records.');
    }
  }

  public viewSiteEquipment(abiProduct: AbiProduct): void {
    if (abiProduct) {
      this.abiProductSelectionService.products = [abiProduct];
      this.navigationService.navigateToState(RouteConstants.ABI_SITE_EQUIPMENT);
    } else {
      this.notificationService.errorMsg('You must choose a product before viewing related site records.');
    }
  }

  public viewRelatedProducts(abiProduct: AbiProduct): void {
    if (abiProduct) {
      this.abiProductSelectionService.products = [abiProduct];
      this.navigationService.navigateToState(RouteConstants.ABI_RELATED_PRODUCTS);
    } else {
      this.notificationService.errorMsg('You must choose a product before viewing related products.');
    }
  }

  public viewEquivalentProducts(abiProduct: AbiProduct): void {
    if (abiProduct) {
      this.abiProductSelectionService.products = [abiProduct];
      this.navigationService.navigateToState(RouteConstants.ABI_EQUIVALENT_PRODUCTS);
    } else {
      this.notificationService.errorMsg('You must choose a product before viewing equivalent products.');
    }
  }

  public viewPreferredProduct(abiProduct: AbiProduct): void {
    if (abiProduct) {
      this.abiProductSelectionService.products = [abiProduct];
      this.navigationService.navigateToState(RouteConstants.ABI_PREFERRED_PRODUCT);
    } else {
      this.notificationService.errorMsg('You must choose a product before viewing preferred products.');
    }
  }

  public toggleInputType(cleanUp: boolean): void {
    if (this.usingScannerInput === true) {
      this.inputTypeButtonText = this.STANDARD_INPUT;
      this.usingScannerInput = false;
    } else {
      if (cleanUp) {
        // initialize searchInput and filters and position to be ready for scan
        this.scannerCleanup();
        this.renderer.selectRootElement('#searchInput').focus();
      }
      this.inputTypeButtonText = this.SCANNER_INPUT;
      this.usingScannerInput = true;
    }
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'compare':
        this.compareSelectedRecords();
        break;
      case 'view':
        this.viewSelectedRecords();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public dataDisplayUpdated(data: AbiProduct[], tbody): void {
    this.searchResults = data;
  }

  public trackByRecordId(index: number, record: AbiProduct) {
    return record.id;
  }

  public onCheckboxClicked(record: AbiProduct): void {
    if (record.selected === false) {
      const index = this.selectedRows.indexOf(record);
      this.selectedRows.splice(index, 1);
    } else {
      this.selectedRows.push(record);
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public toggledInputTypeViaKeyboard: boolean = false;
  public executeSearchViaKeyboard(event: KeyboardEvent): void {
    if (!this.toggledInputTypeViaKeyboard) {
      this.executeSearch();
    }
    this.toggledInputTypeViaKeyboard = false;
  }

  public toggleInputTypeViaKeyboard(event: KeyboardEvent): void {
    this.toggledInputTypeViaKeyboard = true;
    event.preventDefault();
    event.stopPropagation();
    this.toggleInputType(true);
  }
}
