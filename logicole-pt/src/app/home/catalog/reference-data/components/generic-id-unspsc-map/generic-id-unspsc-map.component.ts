import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {GenericIdUnspscMap} from '../../../models/generic-id-unspsc-map.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {GenericIdUnspscMapDetailComponent} from './generic-id-unspsc-map-detail/generic-id-unspsc-map-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {AbiTaxonomyApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service';
import {UnspscRef} from '../../../models/unspsc-ref.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-generic-id-unspsc-maps',
  templateUrl: './generic-id-unspsc-map.component.html'
})
export class GenericIdUnspscMapComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public genericIdUnspscMaps: GenericIdUnspscMap[];
  public commodities: Map<number, string>;
  public showDetailPanel: boolean = false;
  public selectedGenericIdUnspscMap: GenericIdUnspscMap;
  public editUnspscGenericDrugMap: string = ElementConstants.CATALOG_REFERENCE_DATA_UNSPSC_GENERICDRUGMAP_UPDATE;

  @ViewChild('genericIdUnspscMapDetailComponent', {static: true})
  public genericIdUnspscMapDetailComponent: GenericIdUnspscMapDetailComponent;
  @ViewChild('genericIdUnspscMapWrapper', {static: true})
  public genericIdUnspscMapWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'genericIdUnspscMapWrapper',
    title: 'United Nations Standard Products and Services Code (UNSPSC) Generic Drug Map',
    headerButtons: [],
    dataFields: [
      {label: 'Generic Drug Id', name: 'genericId', sortable: true, filterable: true, exportable: true},
      {label: 'Commodity', name: 'unspscRef.commodityTitle', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'genericId', label: 'Generic Drug Id'},
        {name: 'unspscRef.commodityTitle', label: 'Commodity'}
      ],
      sortDirection: '',
      defaultSortField: 'genericId'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'genericIdUnspscMaps',
      columns: [
        {fieldName: 'genericId', header: 'Generic Drug Id'},
        {fieldName: 'unspscRef.commodityTitle', header: 'Commodity'},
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

    if (this.permissionService.checkElements(this.editUnspscGenericDrugMap)){
      this.showDetailPanel = false;
    }
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.genericIdUnspscMapDetailComponent) {
        this.genericIdUnspscMapDetailComponent.setVisibility(false);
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
    const subscription = this.catalogLookupService.getCollectionData('genericIdUnspscMap',
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.genericIdUnspscMaps = result;
        this.populateDataWrapper();

      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.genericIdUnspscMapWrapperComponent.populateDataList(this.genericIdUnspscMaps);
  }

  public dataDisplayUpdated(data: GenericIdUnspscMap[]) {
    this.genericIdUnspscMaps = data.length ? data : [];
  }

  public addNewGenericIdUnspscMap() {
    this.selectedGenericIdUnspscMap = new GenericIdUnspscMap();
    this.selectedGenericIdUnspscMap.unspscRef = new UnspscRef();
    this.displayDetailPanel(true);
  }

  public showDetails(genericIdUnspscMap: GenericIdUnspscMap) {
    this.selectedGenericIdUnspscMap = this.utilService.deepCopy(genericIdUnspscMap);
    this.genericIdUnspscMapDetailComponent.genericIdUnspscMap = this.utilService.deepCopy(genericIdUnspscMap);
    this.genericIdUnspscMapDetailComponent.getTaxonomyLevelDetails(genericIdUnspscMap.unspscRef.commodityId);
    if (this.permissionService.checkElements(this.editUnspscGenericDrugMap)) {
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewGenericIdUnspscMap: boolean) {
    if (this.genericIdUnspscMapDetailComponent) {
      this.genericIdUnspscMapDetailComponent.setType(isNewGenericIdUnspscMap);
      this.genericIdUnspscMapDetailComponent.setVisibility(true);

    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.genericIdUnspscMapDetailComponent) {
      this.genericIdUnspscMapDetailComponent.setVisibility(false);
    }
  }

  public submit(genericIdUnspscMap: GenericIdUnspscMap) {
   this.upsertGenericIdUnspscMap(genericIdUnspscMap);
  }

  private upsertGenericIdUnspscMap(genericIdUnspscMap: GenericIdUnspscMap) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord('genericIdUnspscMap', JSON.parse(JSON.stringify(genericIdUnspscMap)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('Generic Drug UNSPSC Map record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('Generic Drug UNSPSC Map record already exists.');
        } else {
          this.notificationService.successMsg('Generic Drug UNSPSC Map record was saved successfully.');
        }
      });
    subscription.add(() => {
      this.isLoading = false;
      if (genericIdUnspscMap.id) {
        this.handleUpdatedGenericIdUnspscMap(genericIdUnspscMap);
      } else {
        this.handleNewGenericIdUnspscMap();
      }
    } );
  }

  private handleUpdatedGenericIdUnspscMap(genericIdUnspscMap: GenericIdUnspscMap) {
    this.loadCriticalItemCategories();
    this.populateDataWrapper();
    const itemCode = this.genericIdUnspscMaps.filter(f => f.genericId === genericIdUnspscMap.genericId
      && f.unspscRef.commodityId === genericIdUnspscMap.unspscRef.commodityId)[0] as GenericIdUnspscMap;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

  private handleNewGenericIdUnspscMap() {
    this.hideDetailPanel();
    this.loadCriticalItemCategories();
  }

  public delete(genericIdUnspscMap: GenericIdUnspscMap) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.deleteCollectionRecord('genericIdUnspscMap', genericIdUnspscMap.id)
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

}
