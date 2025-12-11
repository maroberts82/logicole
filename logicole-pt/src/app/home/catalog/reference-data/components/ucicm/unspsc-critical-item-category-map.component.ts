import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {UnspscCriticalItemCategoryMap} from '../../../models/unspsc-critical-item-category-map.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UnspscCriticalItemCategoryMapDetailComponent} from './ucicm-detail/unspsc-critical-item-category-map-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {CriticalItemCategoryRef} from '../../../../jmlfdc-admin/abi-management/models/critical-item-category-record.model';
import {AbiTaxonomyApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-unspsc-critical-item-category-maps',
  templateUrl: './unspsc-critical-item-category-map.component.html'
})
export class UnspscCriticalItemCategoryMapComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public unspscCriticalItemCategoryMaps: any[];
  public showDetailPanel: boolean = false;
  public selectedUnspscCriticalItemCategoryMap: any;
  public editunspscCriticalItemMap: string = ElementConstants.CATALOG_REFERENCE_DATA_UNSPSC_CRITICALITEMMAP_UPDATE;

  @ViewChild('unspscCriticalItemCategoryMapDetailComponent', {static: true})
  public unspscCriticalItemCategoryMapDetailComponent: UnspscCriticalItemCategoryMapDetailComponent;
  @ViewChild('unspscCriticalItemCategoryMapWrapper', {static: true})
  public unspscCriticalItemCategoryMapWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'unspscCriticalItemCategoryMapWrapper',
    title: 'United Nations Standard Products and Services Code (UNSPSC) Critical Item Category Map',
    headerButtons: [],
    dataFields: [
      {label: 'Critical Item Category', name: 'criticalItemCategoryRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Commodity', name: 'commodityTitle', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'criticalItemCategoryRef.name', label: 'Critical Item Category'},
        {name: 'commodityTitle', label: 'Commodity'}
      ],
      sortDirection: '',
      defaultSortField: 'commodityTitle'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'unspscCriticalItemCategoryMaps',
      columns: [
        {fieldName: 'criticalItemCategoryRef.name', header: 'Critical Item Category'},
        {fieldName: 'commodityTitle', header: 'Commodity'},
      ]
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  constructor(

              public abiTaxonomyApiService: AbiTaxonomyApiService,
              private notificationService: NotificationService,
              private catalogLookupService: CatalogLookupService,
              private utilService: UtilService,
              protected permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadCriticalItemCategories();
    if (this.permissionService.checkElements(this.editunspscCriticalItemMap)){
      this.showDetailPanel = false;
    }
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.unspscCriticalItemCategoryMapDetailComponent) {
        this.unspscCriticalItemCategoryMapDetailComponent.setVisibility(false);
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
    const subscription = this.catalogLookupService.getCollectionData('unspscCriticalItemCategoryMap',
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.unspscCriticalItemCategoryMaps = result;
        this.getCommodities();
        this.populateDataWrapper();

      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.unspscCriticalItemCategoryMapWrapperComponent.populateDataList(this.unspscCriticalItemCategoryMaps);
  }

  public dataDisplayUpdated(data: any[]) {
    this.unspscCriticalItemCategoryMaps = data.length ? data : [];
  }

  public addNewUnspscCriticalItemCategoryMap() {
    this.selectedUnspscCriticalItemCategoryMap = new UnspscCriticalItemCategoryMap();
    this.selectedUnspscCriticalItemCategoryMap.criticalItemCategoryRef = new CriticalItemCategoryRef();
    this.displayDetailPanel(true);
  }

  public showDetails(unspscCriticalItemCategoryMap: UnspscCriticalItemCategoryMap) {
    this.selectedUnspscCriticalItemCategoryMap = this.utilService.deepCopy(unspscCriticalItemCategoryMap);
    this.unspscCriticalItemCategoryMapDetailComponent.unspscCriticalItemCategoryMap = this.utilService.deepCopy(unspscCriticalItemCategoryMap);
    this.unspscCriticalItemCategoryMapDetailComponent.getCriticalItemRef(unspscCriticalItemCategoryMap.unspscCode);
    if (this.permissionService.checkElements(this.editunspscCriticalItemMap)) {
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewUnspscCriticalItemCategoryMap: boolean) {
    if (this.unspscCriticalItemCategoryMapDetailComponent) {
      this.unspscCriticalItemCategoryMapDetailComponent.setType(isNewUnspscCriticalItemCategoryMap);
      this.unspscCriticalItemCategoryMapDetailComponent.setVisibility(true);

    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.unspscCriticalItemCategoryMapDetailComponent) {
      this.unspscCriticalItemCategoryMapDetailComponent.setVisibility(false);
    }
  }

  public submit(unspscCriticalItemCategoryMap: UnspscCriticalItemCategoryMap) {
   this.upsertUnspscCriticalItemCategoryMap(unspscCriticalItemCategoryMap);
  }

  private upsertUnspscCriticalItemCategoryMap(unspscCriticalItemCategoryMap: UnspscCriticalItemCategoryMap) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord('unspscCriticalItemCategoryMap', JSON.parse(JSON.stringify(unspscCriticalItemCategoryMap)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('UNSPSC Critical Item Category Map record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('UNSPSC Critical Item Category Map record already exists.');
        } else {
          this.notificationService.successMsg('UNSPSC Critical Item Category Map record was saved successfully.');
        }
      });
    subscription.add(() => {
      this.isLoading = false;
      if (unspscCriticalItemCategoryMap.id) {
        this.handleUpdatedUnspscCriticalItemCategoryMap(unspscCriticalItemCategoryMap);
      } else {
        this.handleNewUnspscCriticalItemCategoryMap();
      }
    } );
  }

  private handleUpdatedUnspscCriticalItemCategoryMap(unspscCriticalItemCategoryMap: UnspscCriticalItemCategoryMap) {
    this.loadCriticalItemCategories();
    this.populateDataWrapper();
    const itemCode = this.unspscCriticalItemCategoryMaps.filter(f => f.criticalItemCategoryRef === unspscCriticalItemCategoryMap.criticalItemCategoryRef
      && f.unspscCode === unspscCriticalItemCategoryMap.unspscCode)[0] as UnspscCriticalItemCategoryMap;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

  private handleNewUnspscCriticalItemCategoryMap() {
    this.hideDetailPanel();
    this.loadCriticalItemCategories();
  }

  public delete(unspscCriticalItemCategoryMap: UnspscCriticalItemCategoryMap) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.deleteCollectionRecord('unspscCriticalItemCategoryMap', unspscCriticalItemCategoryMap.id)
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
        }
      });
    subscription.add(() => this.isLoading = false);
  }

  public getCommodities() {
    for (let i = 0; i < this.unspscCriticalItemCategoryMaps.length; i++){
      this.getCommodity(this.unspscCriticalItemCategoryMaps[i].unspscCode)
        .pipe(takeUntil(this.destroy$),
          finalize(() => this.isLoading = false))
        .subscribe((result) => {
          this.unspscCriticalItemCategoryMaps[i].commodityTitle = result.commodityTitle;
        });
    }
  }

  public getCommodity(unspscCode) {
    if (typeof unspscCode === 'number') {
      return this.abiTaxonomyApiService.getTaxonomyLevelDetailsByUnspscCode(unspscCode);
    }
  }

}
