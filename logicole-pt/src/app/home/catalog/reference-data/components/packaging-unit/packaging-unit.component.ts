import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {PackagingUnitDetailComponent} from './packaging-unit-detail/packaging-unit-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {PackageUnit} from '../../../../abi-search/models/package-unit.model';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-packaging-unit',
  templateUrl: './packaging-unit.component.html'
})
export class PackagingUnitComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public packagingUnits: any[];
  public showDetailPanel: boolean = false;
  public selectedPackagingUnit: any;
  public editEPIType: string = ElementConstants.CATALOG_REFERENCE_DATA_PACKAGING_UNIT_UPDATE;

  @ViewChild('packagingUnitDetailComponent', {static: true})
  public packagingUnitDetailComponent: PackagingUnitDetailComponent;
  @ViewChild('packagingUnitWrapper', {static: true})
  public packagingUnitWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'packagingUnitWrapper',
    title: 'Packaging Units',
    headerButtons: [],
    dataFields: [

      {label: 'Pack Text', name: 'packText', sortable: true, filterable: true, exportable: true},
      {label: 'ANSI', name: 'ansiPackUnit', sortable: true, filterable: true, exportable: true},
      {label: 'DoD', name: 'dodPackUnit', sortable: true, filterable: true, exportable: true},
      {label: 'Packaging', name: 'isPackUnitText', sortable: true, filterable: true, exportable: true},
      {label: 'Size', name: 'isSizeUnitText', sortable: true, filterable: true, exportable: true},
      {label: 'Weight', name: 'isWeightUnitText', sortable: true, filterable: true, exportable: true},
    ],
    sortSettings: {
      sortFields: [

        {name: 'packText', label: 'Pack Text'},
        {name: 'ansiPackUnit', label: 'ANSI'},
        {name: 'dodPackUnit', label: 'DoD'},
        {name: 'isPackUnitText', label: 'Packaging'},
        {name: 'isSizeUnitText', label: 'Size'},
        {name: 'isWeightUnitText', label: 'Weight'},
      ],
      sortDirection: '',
      defaultSortField: 'packText'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'packagingUnits',
      columns: [
        {fieldName: 'packText', header: 'Pack Text'},
        {fieldName: 'ansiPackUnit', header: 'ANSI'},
        {fieldName: 'dodPackUnit', header: 'DoD'},
        {fieldName: 'isPackUnit', header: 'Packaging', dataType: 'boolean', booleanFalse: 'No', booleanTrue: 'Yes'},
        {fieldName: 'isSizeUnit', header: 'Size', dataType: 'boolean', booleanFalse: 'No', booleanTrue: 'Yes'},
        {fieldName: 'isWeightUnit', header: 'Weight', dataType: 'boolean', booleanFalse: 'No', booleanTrue: 'Yes'},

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
    this.loadPackagingUnits();
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.packagingUnitDetailComponent) {
        this.packagingUnitDetailComponent.setVisibility(false);
      }
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadPackagingUnits();
  }

  private loadPackagingUnits() {

    this.isLoading = true;
    const subscription = this.catalogLookupService.getCollectionData('packageUnit',
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.packagingUnits = result;
        for (let i = 0; i < this.packagingUnits.length; i++) {
          this.packagingUnits[i].isPackUnitText = this.packagingUnits[i].isPackUnit ? 'Yes' : 'No';
          this.packagingUnits[i].isSizeUnitText = this.packagingUnits[i].isSizeUnit ? 'Yes' : 'No';
          this.packagingUnits[i].isWeightUnitText = this.packagingUnits[i].isWeightUnit ? 'Yes' : 'No';
        }
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.packagingUnitWrapperComponent.populateDataList(this.packagingUnits);
  }

  public dataDisplayUpdated(data: PackageUnit[]) {
    this.packagingUnits = data.length ? data : [];
  }

  public addNewPackagingUnit() {
    this.selectedPackagingUnit = new PackageUnit();
    this.selectedPackagingUnit.allowDelete = true;
    this.displayDetailPanel(true);
  }

  public showDetails(packagingUnit: PackageUnit) {
    this.selectedPackagingUnit = this.utilService.deepCopy(packagingUnit);
    if (this.permissionService.checkElements(this.editEPIType)) {
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewPackagingUnit: boolean) {
    if (this.packagingUnitDetailComponent) {
      this.packagingUnitDetailComponent.setType(isNewPackagingUnit);
      this.packagingUnitDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.packagingUnitDetailComponent) {
      this.packagingUnitDetailComponent.setVisibility(false);
    }
  }

  public submit(packagingUnit: PackageUnit) {
   this.upsertPackagingUnit(packagingUnit);
  }

  private upsertPackagingUnit(packagingUnit: PackageUnit) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord('packageUnit', JSON.parse(JSON.stringify(packagingUnit)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('Package Unit record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('Package Unit record already exists.');
        } else {
          this.notificationService.successMsg('Package Unit record was saved successfully.');
        }

        if (packagingUnit.id) {
          this.handleUpdatedPackagingUnit(packagingUnit);
        } else {
          this.handleNewPackagingUnit();
        }
        this.abiDropDownListsService.reloadPackageUnitList();
      });
    subscription.add(() => this.isLoading = false);
  }

  private handleUpdatedPackagingUnit(packagingUnit: PackageUnit) {
    this.loadPackagingUnits();
    this.populateDataWrapper();
    const itemCode = this.packagingUnits.filter(f => f.isPackUnit === packagingUnit.isPackUnit
      && f.isSizeUnit === packagingUnit.isSizeUnit
      && f.isWeightUnit === packagingUnit.isWeightUnit
      && f.ansiPackUnit === packagingUnit.ansiPackUnit
      && f.dodPackUnit === packagingUnit.dodPackUnit
      && f.packText === packagingUnit.packText)[0] as PackageUnit;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

  private handleNewPackagingUnit() {
    this.hideDetailPanel();
    this.loadPackagingUnits();
  }

  public delete(packagingUnit: PackageUnit) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.deleteCollectionRecord('packageUnit', packagingUnit.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.loadPackagingUnits();
        this.populateDataWrapper();
        this.hideDetailPanel();

        if (result === 0){
          this.notificationService.errorMsg('No record was deleted.');
        } else {
          this.notificationService.successMsg('Collection record was successfully deleted.');
        }
      });
    subscription.add(() => this.isLoading = false);
    this.abiDropDownListsService.reloadPackageUnitList();
  }

}
