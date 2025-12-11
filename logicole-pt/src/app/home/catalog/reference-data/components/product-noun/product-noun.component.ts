import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ProductNoun} from '../../../models/product-noun.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ProductNounDetailComponent} from './product-noun-detail/product-noun-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-product-noun',
  templateUrl: './product-noun.component.html'
})
export class ProductNounComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public productNouns: ProductNoun[];
  public showDetailPanel: boolean = false;
  public selectedProductNoun: ProductNoun;
  public editproductNoun: string = ElementConstants.CATALOG_REFERENCE_DATA_PRODUCT_NOUN_UPDATE;

  @ViewChild('productNounDetailComponent', {static: true})
  public productNounDetailComponent: ProductNounDetailComponent;
  @ViewChild('productNounWrapper', {static: true})
  public productNounWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'productNounWrapper',
    title: 'Product Noun',
    headerButtons: [],
    dataFields: [
      {label: 'Product Noun', name: 'productNoun', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'productNoun', label: 'Product Noun'}
      ],
      sortDirection: '',
      defaultSortField: 'productNoun'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'productNouns',
      columns: [
        {fieldName: 'productNoun', header: 'Product Noun'},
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
              private utilService: UtilService ,
              protected permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadproductNouns();
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.productNounDetailComponent) {
        this.productNounDetailComponent.setVisibility(false);
      }
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadproductNouns();
    if (this.permissionService.checkElements(this.editproductNoun)){
      this.showDetailPanel = false;
    }
  }

  private loadproductNouns() {

    this.isLoading = true;
    const subscription = this.catalogLookupService.getCollectionData('productNoun',
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.productNouns = result;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.productNounWrapperComponent.populateDataList(this.productNouns);
  }

  public dataDisplayUpdated(data: ProductNoun[]) {
    this.productNouns = data.length ? data : [];
  }

  public addNewProductNoun() {
    this.selectedProductNoun = new ProductNoun();
    this.displayDetailPanel(true);
  }

  public showDetails(productNoun: ProductNoun) {
    this.selectedProductNoun = this.utilService.deepCopy(productNoun);
    if (this.permissionService.checkElements(this.editproductNoun)) {
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewProductNoun: boolean) {
    if (this.productNounDetailComponent) {
      this.productNounDetailComponent.setType(isNewProductNoun);
      this.productNounDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.productNounDetailComponent) {
      this.productNounDetailComponent.setVisibility(false);
    }
  }

  public submit(productNoun: ProductNoun) {
   this.upsertProductNoun(productNoun);
  }

  private upsertProductNoun(productNoun: ProductNoun) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord('productNoun', JSON.parse(JSON.stringify(productNoun)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('Product Noun record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('Product Noun record already exists.');
        } else {
          this.notificationService.successMsg('Product Noun record was saved successfully.');
        }
      });
    subscription.add(() => {
      this.isLoading = false;
      if (productNoun.id) {
        this.handleUpdatedProductNoun(productNoun);
      } else {
        this.handleNewProductNoun();
      }
      this.abiDropDownListsService.reloadProductNounList();
    } );
  }

  private handleUpdatedProductNoun(productNoun: ProductNoun) {
    this.loadproductNouns();
    this.populateDataWrapper();
    const itemCode = this.productNouns.filter(f => f.productNoun === productNoun.productNoun)[0] as ProductNoun;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

  private handleNewProductNoun() {
    this.hideDetailPanel();
    this.loadproductNouns();
  }

  public delete(productNoun: ProductNoun) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.deleteCollectionRecord('productNoun', productNoun.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.loadproductNouns();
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
      this.abiDropDownListsService.reloadProductNounList();
    });
  }

}
