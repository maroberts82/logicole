import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ProductType} from '../../../models/product-type.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ProductTypeDetailComponent} from './product-type-detail/product-type-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-product-type',
  templateUrl: './product-type.component.html'
})
export class ProductTypeComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public productTypes: ProductType[];
  public showDetailPanel: boolean = false;
  public selectedProductType: ProductType;
  public editproductType: string = ElementConstants.CATALOG_REFERENCE_DATA_PRODUCT_TYPE_UPDATE;

  @ViewChild('productTypeDetailComponent', {static: true})
  public productTypeDetailComponent: ProductTypeDetailComponent;
  @ViewChild('productTypeWrapper', {static: true})
  public productTypeWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'productTypeWrapper',
    title: 'Product Type',
    headerButtons: [],
    dataFields: [
      {label: 'Product Type', name: 'productType', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'productType', label: 'Product Type'}
      ],
      sortDirection: '',
      defaultSortField: 'productType'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'productTypes',
      columns: [
        {fieldName: 'productType', header: 'Product Type'},
      ]
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  constructor(private notificationService: NotificationService,
              private catalogLookupService: CatalogLookupService,
              public abiDropDownListsService: DropDownListsApiService,
              private utilService: UtilService,
              protected permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadproductTypes();
    if (this.permissionService.checkElements(this.editproductType)){
      this.showDetailPanel = false;
    }
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.productTypeDetailComponent) {
        this.productTypeDetailComponent.setVisibility(false);
      }
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadproductTypes();
  }

  private loadproductTypes() {

    this.isLoading = true;
    const subscription = this.catalogLookupService.getCollectionData('productType',
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.productTypes = result;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.productTypeWrapperComponent.populateDataList(this.productTypes);
  }

  public dataDisplayUpdated(data: ProductType[]) {
    this.productTypes = data.length ? data : [];
  }

  public addNewProductType() {
    this.selectedProductType = new ProductType();
    this.displayDetailPanel(true);
  }

  public showDetails(productType: ProductType) {
    this.selectedProductType = this.utilService.deepCopy(productType);
    if (this.permissionService.checkElements(this.editproductType)) {
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewProductType: boolean) {
    if (this.productTypeDetailComponent) {
      this.productTypeDetailComponent.setType(isNewProductType);
      this.productTypeDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.productTypeDetailComponent) {
      this.productTypeDetailComponent.setVisibility(false);
    }
  }

  public submit(productType: ProductType) {
   this.upsertProductType(productType);
  }

  private upsertProductType(productType: ProductType) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord('productType', JSON.parse(JSON.stringify(productType)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('Product Type record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('Product Type record already exists.');
        } else {
          this.notificationService.successMsg('Product Type record was saved successfully.');
        }
      });
    subscription.add(() => {
      this.isLoading = false;
      if (productType.id) {
        this.handleUpdatedProductType(productType);
      } else {
        this.handleNewProductType();
      }
      this.abiDropDownListsService.reloadProductTypeList();
    } );
  }

  private handleUpdatedProductType(productType: ProductType) {
    this.loadproductTypes();
    this.populateDataWrapper();
    const itemCode = this.productTypes.filter(f => f.productType === productType.productType)[0] as ProductType;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

  private handleNewProductType() {
    this.hideDetailPanel();
    this.loadproductTypes();
  }

  public delete(productType: ProductType) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.deleteCollectionRecord('productType', productType.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.loadproductTypes();
        this.populateDataWrapper();
        this.hideDetailPanel();

        if (result === 0){
          this.notificationService.errorMsg('No record was deleted.');
        } else {
          this.notificationService.successMsg('Collection record was successfully deleted.');
        }
      });
    subscription.add(() => {
      this.isLoading = false;
      this.abiDropDownListsService.reloadProductTypeList();
    });
  }

}
