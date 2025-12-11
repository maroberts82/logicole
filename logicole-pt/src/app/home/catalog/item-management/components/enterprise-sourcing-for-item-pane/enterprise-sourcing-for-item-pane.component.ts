import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {ItemService} from '../../services/item.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {Seller} from '@lc-seller-models';
import {NgForm} from '@angular/forms';
import {LoggerService, NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import { SellerService } from 'app/home/order/seller/services/seller.service';
import {EnterpriseSourcing} from '../../../models/enterprise-sourcing.model';
import {PackageUnit} from '../../../../abi-search/models/package-unit.model';
import {EnterpriseSourcingService} from '../../../enterprise-sourcing-management/services/enterprise-sourcing.service';
import {PermissionService} from '../../../../../services/permission.service';
import {AbiUtilityApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service';
import {UtilService} from '../../../../../services/util.service';
import {ItemRef} from '../../../models/item-ref.model';

@Component({
  selector: 'lc-enterprise-sourcing-for-item-pane',
  templateUrl: './enterprise-sourcing-for-item-pane.component.html',
  styles: []
})
export class EnterpriseSourcingForItemPaneComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public hasCreateEnterpriseSourcingPermission: boolean = false;
  public enterpriseSourcingRecordsLoading: boolean = false;

  @ViewChild('enterpriseSourcingRecordsTableWrapper')
  public enterpriseSourcingRecordsTableWrapperComponent: LcDataWrapperComponent;
  public enterpriseSourcingRecordsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'enterpriseSourcingRecordsTableWrapper',
    title: 'Enterprise Sourcing Records',
    dataFields: [
      {name: 'enterpriseSourcingIdentifier', label: 'Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'packageUnitDescription', label: 'Packaging', filterable: true, sortable: true, exportable: true},
      {name: 'price', label: 'Price', filterable: true, sortable: true, exportable: true},
      {name: 'sellerRef.sellerName', label: 'Supplier Name', filterable: true, sortable: true, exportable: true},
      {name: 'sellerRef.sellerType', label: 'Supplier Type', filterable: true, sortable: true, exportable: true},
      {name: 'sellerProductIdentifier', label: 'Supplier Product Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'sellerProductIdentifierType', label: 'Supplier Product Identifier Type', filterable: true, sortable: true, exportable: true},
    ],
    headerButtons: [],
    showRefresh: true,
    exportSettings: {
      columns: [
        {
          header: 'Identifier',
          fieldName: 'enterpriseSourcingIdentifier'
        },
        {
          header: 'Packaging',
          fieldName: 'packageUnitDescription'
        },
        {
          header: 'Price',
          fieldName: 'price'
        },
        {
          header: 'Seller Name',
          fieldName: 'sellerRef.sellerName'
        },
        {
          header: 'Seller Type',
          fieldName: 'sellerRef.sellerType'
        },
        {
          header: 'Seller Product Identifier',
          fieldName: 'sellerProductIdentifier'
        },
        {
          header: 'Seller Product Identifier Type',
          fieldName: 'sellerProductIdentifierType'
        }
      ],
      generateHeaders: true,
      fileName: 'enterpriseSourcingRecordsForItem',
      exportAsExcelCsv: false,
    },
    isCollapsible: true,
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public availableAssetsPagingSelections: number[] = [10, 25, 50, 75, 100];

  private newEnterpriseSourcingHeaderButton: LcHeaderButton = {
    actionId: 'newEnterpriseSourcingRecord',
    text: 'New',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Click here to create a new Enterprise Sourcing Record',
      placement: 'top',
      ariaLabel: 'Click here to create a new Enterprise Sourcing Record'
    }
  };

  public editEnterpriseSourcingList: Array<EnterpriseSourcing>;
  public editEnterpriseSourcing: EnterpriseSourcing = null;
  public allEnterpriseSourcing: Array<EnterpriseSourcing>;

  public minQuantityValue: number = 1;
  public maxQuantityValue: number = 999999;
  public sellerProductIdentifierTypeListList: Array<string> = [
    'ISBN',
    'LOC',
    'MFG/PN',
    'NDC',
    'NSN',
    'UCC/EA',
    'VCN'
  ];
  public packageUnitOptionValueList: any[];
  public loadingPackageUnits: boolean = false;
  public packageUnitList: Array<PackageUnit> = [];

  public loadingSellers: boolean = false;
  public sellers: Array<Seller> = [];
  public sellerValueList: any[];
  public selectedSeller: any;
  public selectedPackageUnit: any;
  private addingNewEnterpriseSourcing: boolean = false;

  @ViewChild('enterpriseSourcingForm') public enterpriseSourcingForm: NgForm;

  constructor(public itemService: ItemService,
              private enterpriseSourcingService: EnterpriseSourcingService,
              private abiUtilityService: AbiUtilityApiService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private logger: LoggerService,
              private sellerService: SellerService) { }

  public ngOnInit() {
    this.hasCreateEnterpriseSourcingPermission = this.permissionService.checkElements(ElementConstants.ITEM_SOURCING_CREATE);
    this.getEnterpriseSourcingRecords(this.itemService.selectedItemSummary.id);
    this.getPackageUnitList();
    this.loadSellers();
    this.addHeaderButton(this.newEnterpriseSourcingHeaderButton, this.hasCreateEnterpriseSourcingPermission);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public enterpriseSourcingAllDataUpdated(data: any): void {
    if (!this.addingNewEnterpriseSourcing) {
      this.itemService.relatedEnterpriseSourcingRecords = data.length ? data : [];
    }
  }

  public enterpriseSourcingDataDisplayUpdated(data: any): void {
    if (!this.addingNewEnterpriseSourcing) {
      this.itemService.relatedEnterpriseSourcingRecords = data.length ? data : [];
    }
  }

  public populateEnterpriseSourcingList(): void {
    this.getEnterpriseSourcingRecords(this.itemService.selectedItemSummary.id);
  }

  public getEnterpriseSourcingRecords(id: string): void {
    this.enterpriseSourcingRecordsLoading = true;
    this.enterpriseSourcingService.getEnterpriseSourcingByItemId(id)
      .pipe(
        finalize(() => {
          this.enterpriseSourcingRecordsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.itemService.relatedEnterpriseSourcingRecords = response;
          this.enterpriseSourcingRecordsTableWrapperComponent.populateDataList(this.itemService.relatedEnterpriseSourcingRecords);
        }
      );
  }

  public getPackageUnitList(): void {
    this.loadingPackageUnits = true;
    this.enterpriseSourcingService.getPackageUnitList()
      .pipe(
        finalize(() => {
          this.loadingPackageUnits = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.packageUnitList = response;
          this.packageUnitOptionValueList = this.packageUnitList.map(unit => {
            return {
              text: `${unit.packText} (${unit.ansiPackUnit})`,
              value: unit.ansiPackUnit
            };
          });
          this.sortPackageList(this.packageUnitOptionValueList);
        }
      );
  }

  public loadSellers(){
    this.loadingSellers = true;
    this.sellers = [];
    this.sellerService.getAllSellers()
      .pipe(finalize(() => {
          this.loadingSellers = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
          this.sellers = result;
        this.sellerValueList = this.sellers.map(sell => {
          return {
            text: `${sell.sellerName}${(sell.sellerTypeRef.sellerType !== null ? ' - ' + sell.sellerTypeRef.sellerType : '')}`,
            value: sell.id
          };
        });
        this.sortPackageList(this.sellerValueList);
        }
      );
  }

  public updateEnterpriseSourcing(item: EnterpriseSourcing): void {
    if (this.selectedSeller) {
      const foundSeller: Seller = this.findSeller(this.selectedSeller.value);
      if (foundSeller) {
        this.editEnterpriseSourcing.sellerRef.id = foundSeller.id;
        this.editEnterpriseSourcing.sellerRef.externalIndicator = foundSeller.isExternal;
        this.editEnterpriseSourcing.sellerRef.sellerName = foundSeller.sellerName;
        this.editEnterpriseSourcing.sellerRef.sellerType = foundSeller.sellerTypeRef.sellerType;
      }
      this.editEnterpriseSourcing.packageUnit = this.selectedPackageUnit.value;
      this.editEnterpriseSourcing.sellerPackageQuantity = this.editEnterpriseSourcing.packageQuantity;
      this.editEnterpriseSourcing.sellerPackageUnit = this.selectedPackageUnit.value;
      this.enterpriseSourcingService.updateEnterpriseSourcing(this.editEnterpriseSourcing)
        .pipe(takeUntil(this.destroy$))
        .subscribe((result) => {
            this.editEnterpriseSourcing = null;
            this.getEnterpriseSourcingRecords(this.itemService.selectedItemSummary.id);
            this.addingNewEnterpriseSourcing = false;
            this.addHeaderButton(this.newEnterpriseSourcingHeaderButton, this.hasCreateEnterpriseSourcingPermission);
            this.notificationService.successMsg('The Item Sourcing record has been saved.');
          }
        );
    }
  }

  public isEditingThisRow(record: EnterpriseSourcing): boolean {
    return this.editEnterpriseSourcing && this.editEnterpriseSourcing.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editEnterpriseSourcing !== null;
  }

  public editClicked(record: EnterpriseSourcing): void {
    this.editEnterpriseSourcing = new EnterpriseSourcing(record);
    this.selectedSeller = null;
    const foundSeller: Seller = this.findSeller(this.editEnterpriseSourcing.sellerRef.id);
    if (foundSeller) {
      this.selectedSeller = {
        text: `${foundSeller.sellerName}${(foundSeller.sellerTypeRef.sellerType !== null ? ' - ' + foundSeller.sellerTypeRef.sellerType : '')}`,
        value: foundSeller.id
      };
    }
    const foundPackageUnit: PackageUnit = this.findPackageUnit(this.editEnterpriseSourcing.packageUnit);
    if (foundPackageUnit) {
      this.selectedPackageUnit = {
        text: `${foundPackageUnit.packText} (${foundPackageUnit.ansiPackUnit})`,
        value: foundPackageUnit.ansiPackUnit
      };
    }

    if (this.allEnterpriseSourcing) {
      this.editEnterpriseSourcingList = this.allEnterpriseSourcing.map(obj => new EnterpriseSourcing(obj));
    }
    this.removeHeaderButton(this.newEnterpriseSourcingHeaderButton, this.hasCreateEnterpriseSourcingPermission);
  }

  public saveClicked(item: EnterpriseSourcing): void {
    if (this.enterpriseSourcingForm && this.isFormValid(this.enterpriseSourcingForm)) {
      this.updateEnterpriseSourcing(item);
    }
  }

  public cancelClicked(item: EnterpriseSourcing): void {
    if (!item.id) {
      this.addingNewEnterpriseSourcing = false;
      this.itemService.relatedEnterpriseSourcingRecords.pop();
    }
    this.allEnterpriseSourcing = this.editEnterpriseSourcingList;
    this.editEnterpriseSourcing = null;
    this.addHeaderButton(this.newEnterpriseSourcingHeaderButton, this.hasCreateEnterpriseSourcingPermission);
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'newEnterpriseSourcingRecord':
        this.editEnterpriseSourcing = this.initializeNewEnterpriseSourcing();
        this.itemService.relatedEnterpriseSourcingRecords.push(this.editEnterpriseSourcing);
        this.addingNewEnterpriseSourcing = true;
        this.removeHeaderButton(this.newEnterpriseSourcingHeaderButton, this.hasCreateEnterpriseSourcingPermission);
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  private sortPackageList(listObject: Array<any>) {
    listObject.sort((left, right) => {
      if (left.text === null) {
        return 1;
      } else if (right.text === null) {
        return -1;
      } else {
        return (left.text.localeCompare(right.text));
      }
    });
  }

  private findSeller(id: string): Seller {
    let foundSeller: Seller = null;
    for (let i = 0; i < this.sellers.length; i++) {
      if (this.sellers[i].id === id) {
        foundSeller = this.sellers[i];
      }
    }
    return foundSeller;
  }

  private findPackageUnit(id: string): PackageUnit {
    let foundPackageUnit: PackageUnit = null;
    for (let i = 0; i < this.packageUnitList.length; i++) {
      if (this.packageUnitList[i].ansiPackUnit === id) {
        foundPackageUnit = this.packageUnitList[i];
      }
    }
    return foundPackageUnit;
  }

  private isFormValid(form: NgForm): boolean {
    if (this.editEnterpriseSourcing.packageQuantity && this.editEnterpriseSourcing.packageQuantity % 1 !== 0) {
      this.notificationService.errorMsg('Package Quantity must be a whole number');
    } else if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton, hasPermission: boolean): void {
    if (hasPermission) {
      const headerButtons = this.enterpriseSourcingRecordsTableWrapperSettings.headerButtons;
      if (headerButtons.length < 1) {
        headerButtons.push(lcHeaderButton);
      }
    }
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton, hasPermission: boolean): void {
    if (hasPermission) {
      const headerButtons = this.enterpriseSourcingRecordsTableWrapperSettings.headerButtons;
      const index: number = headerButtons.indexOf(lcHeaderButton);
      if (index !== -1) {
        headerButtons.splice(index, 1);
      }
    }
  }

  private initializeNewEnterpriseSourcing() {
    const enterpriseSourcing: EnterpriseSourcing = new EnterpriseSourcing();
    if (this.sellerProductIdentifierTypeListList && this.sellerProductIdentifierTypeListList.length > 0) {
      enterpriseSourcing.sellerProductIdentifierType = this.sellerProductIdentifierTypeListList[0];
    }

    if (this.packageUnitOptionValueList && this.packageUnitOptionValueList.length > 0) {
      this.selectedPackageUnit = this.packageUnitOptionValueList[0];
    }

    if (this.sellerValueList && this.sellerValueList.length > 0) {
      this.selectedSeller = this.sellerValueList[0];
    }

    enterpriseSourcing.itemRef = new ItemRef();
    enterpriseSourcing.itemRef.id = this.itemService.selectedItemSummary.id;
    enterpriseSourcing.itemRef.commodityType = this.itemService.selectedItemSummary.commodityType;
    enterpriseSourcing.itemRef.enterpriseProductIdentifier = this.itemService.selectedItemSummary.enterpriseProductIdentifier;
    enterpriseSourcing.itemRef.manufacturer = this.itemService.selectedItemSummary.manufacturer;
    enterpriseSourcing.itemRef.manufacturerCatalogNumber = this.itemService.selectedItemSummary.manufacturerCatalogNumber;
    enterpriseSourcing.itemRef.longItemDescription = this.itemService.selectedItemSummary.longItemDescription;

    enterpriseSourcing.enterpriseProductIdentifier = this.itemService.selectedItemSummary.enterpriseProductIdentifier;
    return enterpriseSourcing;
  }
}
