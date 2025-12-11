import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {CatalogItem} from '../../../models/catalog-item.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SuggestedItem} from '../../../models/suggested-item.model';
import {CatalogService} from '../../services/catalog.service';
import {Catalog} from '../../../models/catalog.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {CurrencyPipe} from '@angular/common';
import {SellerRef} from '../../../../fulfillment/models/seller-ref.model';
import {CustomAttribute} from '../../../models/custom-attribute.model';
import {PackagingDetail} from '../../../models/packaging-detail.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-catalog-sourcing',
  templateUrl: './catalog-sourcing.component.html'
})
export class CatalogSourcingComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public inputId: string;
  @Input() public catalogItemRecord: CatalogItem;
  @Input() public currentlyActive: boolean;
  @Input() public isReadonly: boolean;

  public showDetailsPane: boolean = false;
  public detailsIsReadOnly: boolean = false;
  public sourcingRecords: Array<Catalog> = [];
  public areCatalogSourcingResultsLoading: boolean = false;
  public templateRecord: CatalogItem = null;
  public detailCatalogItemRecord: CatalogItem = new CatalogItem();

  public hasCatalogSourcingCreatePermission: boolean = false;
  public hasCatalogSourcingEditPermission: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('catalogSourcingWrapper')
  public catalogSourcingWrapper: LcDataWrapperComponent;
  public catalogSourcingWrapperSettings: LcDataWrapperSettings = {
    id: 'catalogSourcingWrapper',
    title: 'Sourcing',
    dataFields: [
      {name: 'supplierName', label: 'Supplier Name', filterable: true, sortable: true, exportable: true},
      {name: 'supplierItemIdentifier', label: 'Supplier Item Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'supplierPackagingUnitText', label: 'Supplier Package Unit', filterable: true, sortable: true, exportable: true},
      {name: 'price', label: 'Supplier Price', filterable: true, sortable: true, exportable: true},
      {name: 'catalogPackagingUnitDescription', label: 'Catalog Packaging', filterable: true, sortable: true, exportable: true},
      {name: 'pricingAgreementNumber', label: 'Pricing Agreement Number', filterable: true, sortable: true, exportable: true},
      {name: 'primaryRecordIndicator', label: 'Default', filterable: true, sortable: true, exportable: true},
    ],
    showRefresh: false,
    headerButtons: [],
    exportSettings: {
      columns: [
        {fieldName: 'supplierName', header: 'Supplier Name'},
        {fieldName: 'supplierItemIdentifier', header: 'Supplier Item Identifier'},
        {fieldName: 'supplierPackagingUnitText', header: 'Supplier Package Unit'},
        {fieldName: 'price', header: 'Supplier Price'},
        {fieldName: 'catalogPackagingUnitDescription', header: 'Catalog Packaging'},
        {fieldName: 'pricingAgreementNumber', header: 'Pricing Agreement Number'},
        {fieldName: 'primaryRecordIndicator', header: 'Default'},
      ],
      generateHeaders: true,
      fileName: 'catalogSourcing',
      exportAsExcelCsv: true,
    },
    sortSettings: {
      sortFields: [
        {name: 'supplierName', label: 'Supplier Name'},
        {name: 'supplierItemIdentifier', label: 'Supplier Item Identifier'},
        {name: 'supplierPackagingUnitText', label: 'Supplier Package Unit'},
        {name: 'price', label: 'Supplier Price'},
        {name: 'catalogPackagingUnitDescription', label: 'Catalog Packaging'},
        {name: 'pricingAgreementNumber', label: 'Pricing Agreement Number'},
        {name: 'primaryRecordIndicator', label: 'Default'},
      ],
      defaultSortField: 'supplierName',
      sortDirection: '-'
    },
    paginationSettings: {
      itemsPerPage: 50
    }
  };

  constructor(private utilService: UtilService,
              private notificationService: NotificationService,
              private catalogService: CatalogService,
              private permissionService: PermissionService,
              private currencyPipe: CurrencyPipe) {
  }

  public ngOnInit(): void {

    this.hasCatalogSourcingCreatePermission = this.permissionService.checkElements(ElementConstants.CATALOG_SOURCING_CREATE);
    this.hasCatalogSourcingEditPermission = this.permissionService.checkElements(ElementConstants.CATALOG_SOURCING_EDIT);
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['catalogItemRecord']) {
      const change = changes['catalogItemRecord'];
      if (change && !this.utilService.isNullOrUndefined(this.catalogItemRecord)) {
        this.onCatalogChanged();
      }
    }
    if (changes['currentlyActive']) {
      const change = changes['currentlyActive'];
      if (change && (this.currentlyActive === true)) {
        this.onCatalogChanged();
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public catalogSourcingDataDisplayUpdated(data: any): void {
  }

  public showDetails(clickedCatalogRecord: Catalog): void {
    this.showDetailsPane = false;
    this.detailCatalogItemRecord = this.utilService.deepCopy(clickedCatalogRecord);
    this.detailCatalogItemRecord.item = this.utilService.deepCopy(this.templateRecord.item);
    this.showDetailsPane = true;
    this.detailsIsReadOnly = true;
  }

  public addNewCatalogSource(): void {
    this.showDetailsPane = false;
    this.detailCatalogItemRecord = this.utilService.deepCopy(this.templateRecord);
    this.detailCatalogItemRecord.id = null;
    this.showDetailsPane = true;
    this.detailsIsReadOnly = false;
  }

  public onSaveDetailsClicked(): void {
    this.catalogService.addCatalogSourcingRecord(this.detailCatalogItemRecord)
      .subscribe((response) => {
        this.notificationService.successMsg('Sourcing has been saved.');
        this.showDetailsPane = false;
        this.onCatalogChanged();
      });
  }

  public onCancelDetailsClicked(): void {
    this.detailCatalogItemRecord = this.utilService.deepCopy(this.templateRecord);
    this.showDetailsPane = false;
  }

  private onCatalogChanged(): void {
    this.areCatalogSourcingResultsLoading = true;
    this.catalogService.getCatalogSourcing(this.catalogItemRecord.catalogItemIdentifier)
      .pipe(
        finalize(() => {
          this.areCatalogSourcingResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
        this.sourcingRecords = response.catalogSourcingRecords;
        this.templateRecord = response.templateRecord;
        if (!this.utilService.isNullOrUndefined(this.templateRecord)) {
          this.templateRecord.isActive = true;
        }
      });
  }
}
