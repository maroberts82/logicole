import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {CriticalItemCategory} from '../../../models/critical-item-category.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {CriticalItemCategoryDetailComponent} from './critical-item-category-detail/critical-item-category-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-critical-item-category',
  templateUrl: './critical-item-category.component.html'
})
export class CriticalItemCategoryComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public criticalItemCategories: CriticalItemCategory[];
  public showDetailPanel: boolean = false;
  public selectedCriticalItemCategory: CriticalItemCategory;
  public editCriticalItemCategory: string = ElementConstants.CATALOG_REFERENCE_DATA_CRITICALITEMCATEGORY_UPDATE;

  @ViewChild('criticalItemCategoryDetailComponent', {static: true})
  public criticalItemCategoryDetailComponent: CriticalItemCategoryDetailComponent;
  @ViewChild('criticalItemCategoryWrapper', {static: true})
  public criticalItemCategoryWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'criticalItemCategoryWrapper',
    title: 'Critical Item Category',
    headerButtons: [],
    dataFields: [
      {label: 'Category', name: 'category', sortable: true, filterable: true, exportable: true},
      {label: 'SubCategory', name: 'subCategory', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'category', label: 'Category'},
        {name: 'subCategory', label: 'SubCategory'}
      ],
      sortDirection: '',
      defaultSortField: 'category'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'criticalItemCategories',
      columns: [
        {fieldName: 'category', header: 'Category'},
        {fieldName: 'subCategory', header: 'SubCategory'},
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
              private utilService: UtilService, protected permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadCriticalItemCategories();
    if (this.permissionService.checkElements(this.editCriticalItemCategory)){
      this.showDetailPanel = false;
    }
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.criticalItemCategoryDetailComponent) {
        this.criticalItemCategoryDetailComponent.setVisibility(false);
      }
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadCriticalItemCategories();
  }

  private loadCriticalItemCategories() {

    this.isLoading = true;
    const subscription = this.catalogLookupService.getCollectionData('criticalItemCategory',
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.criticalItemCategories = result;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.criticalItemCategoryWrapperComponent.populateDataList(this.criticalItemCategories);
  }

  public dataDisplayUpdated(data: CriticalItemCategory[]) {
    this.criticalItemCategories = data.length ? data : [];
  }

  public addNewCriticalItemCategory() {
    this.selectedCriticalItemCategory = new CriticalItemCategory();
    this.displayDetailPanel(true);
  }

  public showDetails(criticalItemCategory: CriticalItemCategory) {
    this.selectedCriticalItemCategory = this.utilService.deepCopy(criticalItemCategory);
    if (this.permissionService.checkElements(this.editCriticalItemCategory)) {
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewCriticalItemCategory: boolean) {
    if (this.criticalItemCategoryDetailComponent) {
      this.criticalItemCategoryDetailComponent.setType(isNewCriticalItemCategory);
      this.criticalItemCategoryDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.criticalItemCategoryDetailComponent) {
      this.criticalItemCategoryDetailComponent.setVisibility(false);
    }
  }

  public submit(criticalItemCategory: CriticalItemCategory) {
   this.upsertCriticalItemCategory(criticalItemCategory);
  }

  private upsertCriticalItemCategory(criticalItemCategory: CriticalItemCategory) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord('criticalItemCategory', JSON.parse(JSON.stringify(criticalItemCategory)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('Critical Item Category record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('Critical Item Category record already exists.');
        } else {
          this.notificationService.successMsg('Critical Item Category record was saved successfully.');
          this.abiDropDownListsService.reloadCriticalItemCategoryList();
        }
      });
    subscription.add(() => {
      this.isLoading = false;
      if (criticalItemCategory.id) {
        this.handleUpdatedCriticalItemCategory(criticalItemCategory);
      } else {
        this.handleNewCriticalItemCategory();
      }
    } );
  }

  private handleUpdatedCriticalItemCategory(criticalItemCategory: CriticalItemCategory) {
    this.loadCriticalItemCategories();
    this.populateDataWrapper();
    const itemCode = this.criticalItemCategories.filter(f => f.subCategory === criticalItemCategory.subCategory
      && f.category === criticalItemCategory.category)[0] as CriticalItemCategory;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

  private handleNewCriticalItemCategory() {
    this.hideDetailPanel();
    this.loadCriticalItemCategories();
  }

  public delete(criticalItemCategory: CriticalItemCategory) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.deleteCollectionRecord('criticalItemCategory', criticalItemCategory.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.loadCriticalItemCategories();
        this.populateDataWrapper();
        this.hideDetailPanel();

        if (result === 0){
          this.notificationService.errorMsg('No record was deleted.');
        } else {
          this.notificationService.successMsg('Collection record was successfully deleted.');
          this.abiDropDownListsService.reloadCriticalItemCategoryList();
        }
      });
    subscription.add(() => this.isLoading = false);
  }

}
