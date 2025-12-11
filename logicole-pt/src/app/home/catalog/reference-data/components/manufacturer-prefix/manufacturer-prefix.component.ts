import {AfterViewInit, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ManufacturerPrefixDetailComponent} from './manufacturer-prefix-detail/manufacturer-prefix-detail.component';
import {UtilService} from '../../../../../services/util.service';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {Business} from '../../../models/business.model';

@Component({
  selector: 'lc-manufacturer-prefix',
  templateUrl: './manufacturer-prefix.component.html'
})
export class ManufacturerPrefixComponent implements OnInit, OnDestroy, AfterViewInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public manufacturerPrefixes: any[];
  public showDetailPanel: boolean = false;
  public selectedManufacturerPrefix: any;
  public readonly BUSINESS_NAME: string = 'businessName';
  public editManufacturerPrefix: string = ElementConstants.CATALOG_REFERENCE_DATA_MANUFACTURER_PREFIX_UPDATE;

  @ViewChild('manufacturerPrefixDetailComponent', {static: true})
  public manufacturerPrefixDetailComponent: ManufacturerPrefixDetailComponent;
  @ViewChild('manufacturerPrefixWrapper', {static: true})
  public manufacturerPrefixWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'manufacturerPrefixWrapper',
    title: 'Manufacturer Enterprise Product Identifier Prefix',
    headerButtons: [],
    dataFields: [
      {label: 'Manufacturer Name', name: 'businessName', sortable: true, filterable: true, exportable: true},
      {label: 'Prefix', name: 'prefix', sortable: true, filterable: true, exportable: true},
      {label: 'Verified', name: 'verifiedText', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'businessName', label: 'Manufacturer Name'},
        {name: 'prefix', label: 'Prefix'},
        {name: 'verifiedText', label: 'Verified'},
      ],
      sortDirection: '',
      defaultSortField: 'businessName'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'manufacturerPrefixes',
      columns: [
        {fieldName: 'businessName', header: 'Manufacturer Name'},
        {fieldName: 'prefix', header: 'Prefix'},
        {fieldName: 'verifiedText', header: 'Verified'},
      ]
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  constructor(private notificationService: NotificationService,
              private catalogLookupService: CatalogLookupService,
              private utilService: UtilService, protected permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadManufacturerPrefixes();
    if (this.permissionService.checkElements(this.editManufacturerPrefix)){
      this.showDetailPanel = false;
    }
  }

  public ngAfterViewInit() {
    setTimeout(() => {
      if (this.manufacturerPrefixDetailComponent) {
        this.manufacturerPrefixDetailComponent.setVisibility(false);
      }
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadManufacturerPrefixes();
  }

  private loadManufacturerPrefixes() {

    this.isLoading = true;
    const subscription = this.catalogLookupService.getCollectionData(this.BUSINESS_NAME,
      null)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.manufacturerPrefixes = result;
        for (let i = 0; i < this.manufacturerPrefixes.length; i++) {
          this.manufacturerPrefixes[i].verifiedText = this.manufacturerPrefixes[i].isVerified ? 'Yes' : 'No';
        }
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);

  }

  private populateDataWrapper() {
    this.manufacturerPrefixWrapperComponent.populateDataList(this.manufacturerPrefixes);
  }

  public dataDisplayUpdated(data: Business[]) {
    this.manufacturerPrefixes = data.length ? data : [];
  }

  public showDetails(manufacturerPrefix: Business) {
    this.selectedManufacturerPrefix = this.utilService.deepCopy(manufacturerPrefix);
    if (this.permissionService.checkElements(this.editManufacturerPrefix)){
      this.displayDetailPanel(false);
    }
  }

  private displayDetailPanel(isNewManufacturerPrefix: boolean) {
    if (this.manufacturerPrefixDetailComponent) {
      this.manufacturerPrefixDetailComponent.setType(isNewManufacturerPrefix);
      this.manufacturerPrefixDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
    if (this.manufacturerPrefixDetailComponent) {
      this.manufacturerPrefixDetailComponent.setVisibility(false);
    }
  }

  public submit(manufacturerPrefix: Business) {
   this.upsertManufacturerPrefix(manufacturerPrefix);
  }

  private upsertManufacturerPrefix(manufacturerPrefix: Business) {
    this.isLoading = true;
    const subscription = this.catalogLookupService.upsertCollectionRecord(this.BUSINESS_NAME, JSON.parse(JSON.stringify(manufacturerPrefix)) )
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        if (result === 0){
          this.notificationService.errorMsg('Manufacturer Prefix record error.');
        } else if (result === -1) {
          this.notificationService.errorMsg('Manufacturer Prefix record already exists.');
        } else {
          this.notificationService.successMsg('Manufacturer Prefix record was saved successfully.');
        }
      });
    subscription.add(() => {
      this.isLoading = false;
      this.handleUpdatedManufacturerPrefix(manufacturerPrefix);
    } );
  }

  private handleUpdatedManufacturerPrefix(manufacturerPrefix: Business) {
    this.loadManufacturerPrefixes();
    this.populateDataWrapper();
    const itemCode = this.manufacturerPrefixes.filter(f => f.businessName === manufacturerPrefix.businessName
      && f.prefix === manufacturerPrefix.prefix && f.isVerified === manufacturerPrefix.isVerified)[0] as Business;
    if (itemCode) {
      this.showDetails(itemCode);
    }
  }

}
