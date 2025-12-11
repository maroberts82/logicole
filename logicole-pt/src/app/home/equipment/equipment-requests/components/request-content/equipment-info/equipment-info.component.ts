import {Component, Input, OnDestroy, OnInit, QueryList, ViewChild, ViewChildren} from '@angular/core';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {EquipmentRecordService} from '../../../../equipment-records/services/equipment-record.service';
import {UtilService} from '../../../../../../services/util.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {EquipmentOptionCategory} from '../../../models/equipment-option-category.model';
import {ReplacementItem} from '../../../models/replacement-item.model';
import {Subject} from 'rxjs';
import {RequestSection} from '../../../constants/request-section';
import {DeviceCodeNomenclatureOption} from '../../../models/device-code-nomenclature-option.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {EquipmentManufacturer} from '../../../models/equipment-manufacture.model';
import {MinimumEssentialCharacteristics} from '../../../../../asset/minimum-essential-characteristics/models/minimum-essential-characteristics.model';
import {MinimumEssentialCharacteristicsRef} from '../../../../../asset/minimum-essential-characteristics/models/minimum-essential-characteristics-ref.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {CatalogItem} from '../../../models/catalog-item.model';
import {RequestedEquipment} from '../../../models/requested-equipment.model';
import {NgForm} from '@angular/forms';
import {Device} from '../../../models/device.model';

@Component({
  selector: 'lc-equipment-info',
  templateUrl: './equipment-info.component.html',
  styles: [`
    hr {
      border-top: 1px solid rgba(0, 0, 0, 0.4);
    }`]
})
export class EquipmentInfoComponent implements OnInit, OnDestroy {

  private equipmentInfoDisabled: boolean;
  private equipmentOptionCategories: EquipmentOptionCategory[];
  public equipmentOptionCategoryNames: string[];
  public mountingTypes: any[];
  public requiresOtherSystems: boolean;
  @Input() public additionalRequestFieldsNeeded: boolean;
  public searchResults: CatalogItem[] = [];
  public catalogSearchResultsDisplayList: CatalogItem[] = [];
  public catalogSearchRecordLimit: number = 500;
  public loadingCatalogSearch: boolean = false;
  public searchText: string;
  public deviceList: DeviceCodeNomenclatureOption[] = [];
  public loadingDevices: boolean;
  public nomenclature: string;
  public manufacturerList: EquipmentManufacturer[] = [];
  public loadingManufacturers: boolean;
  public manufacturer: string;
  public mecList: MinimumEssentialCharacteristics[] = [];
  public mecDisplayList: MinimumEssentialCharacteristics[] = [];
  public loadingMec: boolean;
  public mecDataWrapperHasSelectedRow: boolean;
  public hasViewSelected1691Permission: boolean;
  public recommendedDisposition: string[] = ['Turn-In', 'Retain'];
  private ecnAlertIndex: number = null;
  public modalDuplicateEcnContent1: string = 'This equipment has already been replaced by Request: ';
  public duplicateRequestId: string;
  public modalDuplicateEcnContent2: string = 'Are you sure you want to continue?';

  public isAnEquipmentQuoteNeeded: boolean;
  public equipmentQuotesSectionName: string = RequestSection.EQUIPMENT_INFORMATION_QUOTES;

  public isPrimaryProduct: boolean = true;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('duplicateEcnMessageBox', { static: true })
  public duplicateEcnMessageBox: LcMessageBoxComponent;
  public duplicateEcnMessageBoxConfig: MessageBoxConfiguration = {
    showCloseButton: false,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showLargeModal: true
  };

  public searchingCatalog: boolean = false;

  @ViewChild('mecDataWrapper')
  public mecDataWrapper: LcDataWrapperComponent;
  public mecDataWrapperSettings: LcDataWrapperSettings = {
    id: 'mecDataWrapper',
    title: 'Equipment Characteristics',
    isInnerObject: true,
    dataFields: [
      {name: 'jsn', label: 'JSN', filterable: true, sortable: true},
      {name: 'nomenclature', label: 'Nomenclature', filterable: true, sortable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 5
    },
    isCollapsible: true
  };

  @ViewChild('primaryCatalogSearchDataWrapper')
  public primaryCatalogSearchDataWrapper: LcDataWrapperComponent;
  @ViewChildren('catalogSearchDataWrapper')
  public catalogSearchDataWrapper: QueryList<LcDataWrapperComponent>;
  public catalogSearchDataWrapperSettings: LcDataWrapperSettings = {
    id: 'catalogSearchDataWrapper',
    title: 'Catalog',
    isInnerObject: true,
    dataFields: [
      {name: 'itemId', label: 'Item Id', filterable: true, sortable: true},
      {name: 'shortItemDesc', label: 'Description', filterable: true, sortable: true},
      {name: 'manufacturerNm', label: 'Manufacturer', filterable: true, sortable: true},
      {name: 'manufCatNum', label: 'Catalog Number', filterable: true, sortable: true},
      {name: 'deviceCd', label: 'Device Code', filterable: true, sortable: true},
      {name: 'deviceText', label: 'Nomenclature', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 5
    },
    isCollapsible: true
  };

  @ViewChild('requirementForm', { static: true }) public requirementForm: NgForm;
  @ViewChild('equipmentProductsForm', { static: true }) public equipmentProductsForm: NgForm;
  @ViewChild('replacedItemsForm') public replacedItemsForm: NgForm;
  @ViewChild('miscForm', { static: true }) public miscForm: NgForm;

  @ViewChild('replacedItemsContent') set replacedItemsContent(element) {
    if (element) {
      setTimeout(_ => {
        // Subscribe to form changes only when element is rendered, as replacedItemsForm can be hidden/shown via ngIf
        this.requestService.replacedItemsForm = this.replacedItemsForm;
        this.subscribeToReplacingItemFormChanges();
      });
    }
  }

  constructor(private equipmentRecordService: EquipmentRecordService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private requestApiService: RequestApiService,
              public requestService: RequestService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.hasViewSelected1691Permission = this.permissionService.checkElements(ElementConstants.ASSET_REFERENCE_DATA_VIEW);
    this.requestService.requirementForm = this.requirementForm;
    this.requestService.equipmentProductsForm = this.equipmentProductsForm;
    this.requestService.miscForm = this.miscForm;
    this.subscribeToFormChanges();
    this.subscribeToDeviceListRefresh();
    this.loadEquipmentOptionCategories();
    this.loadMountingTypes();
    this.loadMecDescriptions();
    this.initiateLoadDevices();
    this.loadManufacturers();
    this.requiresOtherSystems = !this.utilService.isStringNullOrEmpty(this.requestService.request.requestInformation.equipment.otherSystemRequired);
    this.checkForRequiredAttachments();
    this.checkIfAdditionalRequestFieldsNeeded();
    this.subscribeToCheckAttachmentCheck();

    this.setManufacturerAndNomenclatureFields();
    if (!this.utilService.isNullOrEmpty(this.requestService.request.requestInformation.equipment.mecRef)) {
      this.mecDataWrapperHasSelectedRow = true;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToFormChanges(): void {
    this.requirementForm.valueChanges
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.verifyEquipmentCriteria();
      });

    this.equipmentProductsForm.valueChanges
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.verifyEquipmentCriteria();
      });

    this.miscForm.valueChanges
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.verifyEquipmentCriteria();
      });
  }

  public subscribeToReplacingItemFormChanges(): void {
    // replacedItemsForm is hidden/shown via ngIf, so we need to subscribe to it separately
    this.replacedItemsForm.valueChanges
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.verifyEquipmentCriteria();
      });
  }

  public subscribeToDeviceListRefresh(): void {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.requestService.refreshDeviceList$,
      this.refreshDevices.bind(this)
    );
  }

  public refreshDevices(): void {
    this.initiateLoadDevices();
    this.setManufacturerAndNomenclatureFields();
  }

  public setManufacturerAndNomenclatureFields(): void {
    this.manufacturer = this.requestService.request.requestInformation.equipment.manufacturer;
    if (!this.utilService.isStringNullOrEmpty(this.requestService.request.requestInformation.equipment.deviceCode)) {
      this.nomenclature = this.requestService.request.requestInformation.equipment.deviceCode + ' - ' + this.requestService.request.requestInformation.equipment.nomenclature;
    }

    if (!this.utilService.isArrayNullOrEmpty(this.requestService.request.requestInformation.products)) {
      this.requestService.request.requestInformation.products.forEach((product: RequestedEquipment) => {
        product.manufacturerOpt = product.manufacturer;
        product.nomenclatureOpt = product.deviceCode + ' - ' + product.nomenclature;
      });
    }
  }

  public checkForRequiredAttachments() {
    this.requestService.verifyEquipmentCriteria(this.requiresOtherSystems);
    this.isAnEquipmentQuoteNeeded = !this.requestService.areEquipmentAttachmentsValid();
  }

  public checkIfAdditionalRequestFieldsNeeded(): void {
    if (this.requestService.request.requestInformation.requestType && (this.requestService.request.requestInformation.requestType.code === 'N' ||
      this.requestService.request.requestInformation.requestType.code === 'A' || this.requestService.request.requestInformation.requestType.code === 'U')) {
      this.additionalRequestFieldsNeeded = true;
    }
  }

  private subscribeToCheckAttachmentCheck() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.requestService.checkAttachments$,
      this.checkForRequiredAttachments.bind(this));
  }

  public verifyEquipmentCriteria(): void {
    setTimeout(() => {
      if (!this.requiresOtherSystems) {
        this.requestService.request.requestInformation.equipment.otherSystemRequired = '';
      }
      this.requestService.verifyEquipmentCriteria(this.requiresOtherSystems);
    });
  }

  public isEquipmentInfoFormDisabled(): boolean {
    return this.equipmentInfoDisabled && !!this.requestService.workflowProcessing;
  }

  private loadEquipmentOptionCategories(): void {
    this.requestApiService.getEquipmentOptionCategories()
      .pipe(takeUntil(this.destroy$))
      .subscribe(options => {
      this.equipmentOptionCategories = options;
      this.equipmentOptionCategoryNames = options.map(option => option.name);
    });
  }

  public getRequirements(categoryName: string): string[] {
    return this.equipmentOptionCategories ? this.equipmentOptionCategories.filter(option => option.name === categoryName).map(option => option.requirements)[0] : [];
  }

  private loadMountingTypes(): void {
    this.requestApiService.getMountingTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(types => {
      this.mountingTypes = this.utilService.sortByName(types, 'equipMountingTypeTx').map(type => type.equipMountingTypeTx);
    });
  }

  public initiateLoadDevices(): void {
    this.requestService.request.requestInformation.equipment.isDeviceCodeLinkedToMec
      ? this.loadDevicesBySelectedMec(true, this.requestService.request.requestInformation.equipment)
      : this.loadDevices(true, this.requestService.request.requestInformation.equipment);

    if (!this.utilService.isArrayNullOrEmpty(this.requestService.request.requestInformation.products)) {
      this.requestService.request.requestInformation.products.forEach((product: RequestedEquipment) => {
        product.isDeviceCodeLinkedToMec
          ? this.loadDevicesBySelectedMec(false, product)
          : this.loadDevices(false, product);
      });
    }
  }

  private setDeviceList(devices: Device[], isPrimaryProduct: boolean, product: RequestedEquipment): void {
    if (isPrimaryProduct) {
      this.deviceList = devices.map(device => ({
        optionValue: device.deviceCode + ' - ' + device.nomenclature,
        deviceCode: device.deviceCode,
        nomenclature: device.nomenclature
      }));
    } else {
      product.deviceList = devices.map(device => ({
        optionValue: device.deviceCode + ' - ' + device.nomenclature,
        deviceCode: device.deviceCode,
        nomenclature: device.nomenclature
      }));
    }
  }

  private clearDeviceList(isPrimaryProduct: boolean, product: RequestedEquipment): void {
    if (isPrimaryProduct) {
      this.deviceList = [];
    } else {
      product.deviceList = [];
    }
  }

  private loadDevices(isPrimaryProduct: boolean, product: RequestedEquipment): void {
    this.loadingDevices = true;
    this.requestApiService.getDevices()
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.loadingDevices = false; }))
      .subscribe(devices => {
      if (!this.utilService.isArrayNullOrEmpty(devices)) {
        this.setDeviceList(devices, isPrimaryProduct, product);
      }
    });
  }

  private loadDevicesBySelectedMec(isPrimaryProduct: boolean, product: RequestedEquipment): void {
    if (this.utilService.isNullOrEmpty(this.requestService.request.requestInformation.equipment.mecRef)
      || this.utilService.isStringNullOrEmpty(this.requestService.request.requestInformation.equipment.mecRef.id)) {
      this.clearDeviceList(isPrimaryProduct, product);
      return;
    }

    this.loadingDevices = true;
    this.requestApiService.getDevicesByMec(this.requestService.request.requestInformation.equipment.mecRef.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.loadingDevices = false; }))
      .subscribe(devices => {
        if (!this.utilService.isArrayNullOrEmpty(devices)) {
          this.setDeviceList(devices, isPrimaryProduct, product);
        } else {
          this.clearDeviceList(isPrimaryProduct, product);
        }
      });
  }

  private loadManufacturers(): void {
    this.loadingManufacturers = true;
    this.requestApiService.getManufacturers()
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.loadingManufacturers = false; }))
      .subscribe(manufacturers => {
      this.manufacturerList = this.utilService.sortByName(manufacturers, 'organizationNm');
    });
  }

  public loadCatItems(isPrimaryProduct: boolean, product: RequestedEquipment, idx?: number): void {
    if (isPrimaryProduct) {
      this.searchingCatalog = true;
    } else {
      product.searchingCatalog = true;
    }
    const searchText: string = isPrimaryProduct ? this.searchText : product.searchText;
    let searchResults: CatalogItem[] = isPrimaryProduct ? this.searchResults : product.searchResults;

    this.requestService.searchSiteEquipmentCatalog(searchText)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.loadingCatalogSearch = false; }))
      .subscribe(result => {
        searchResults = result;

      if (product.isFoundInCatalog) {
        const idx = searchResults.map(item => item.itemId).indexOf(product.catalogId);
        if (idx > -1) {
          searchResults[idx]['selected'] = true;
        }
      }

      if (isPrimaryProduct && this.primaryCatalogSearchDataWrapper) {
        this.refreshDataList(this.primaryCatalogSearchDataWrapper);
        this.primaryCatalogSearchDataWrapper.populateDataList(searchResults);
      } else if (!isPrimaryProduct && this.catalogSearchDataWrapper) {
        this.catalogSearchDataWrapper.forEach((dataWrapperComponent: LcDataWrapperComponent) => {
          if (dataWrapperComponent?.uniqueElementIndex === idx.toString()) {
            this.refreshDataList(dataWrapperComponent);
            dataWrapperComponent.populateDataList(searchResults);
          }
        });
      }
    });
  }

  // TODO: Move this logic to BT
  public doECNItemVerification(item: ReplacementItem, index): void {
    if (!this.requestService.request.requestInformation.customer) {
      this.notificationService.errorMsg('The verification can not be completed until a customer is selected');
    } else if (item.ecn && this.requestService.request.requestInformation.customer) {
      item.ecn = this.formatEcn(item.ecn);
      this.requestApiService.verifyEcn(item.ecn, this.requestService.request.requestInformation.customer.customerId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(record => {
        if (record) {
          item.name = record.deviceText;
          item.acquisitionDate = new Date(record.acquisitionDate);
          item.lifeExpectancy = record.devclfExpctnQty + ' YEARS';
          item.condition = this.equipmentRecordService.convertConditionCodeToString(record.supplyCond);
          item.disposal = '';
          item.dupEcnEqpmtReqstId = record.equipmentRequestId;
          if (record.equipmentRequestId) {
            this.openVerifyDupEcn(record.equipmentRequestId, index);
          }
        } else {
          item.name = '';
          item.acquisitionDate = null;
          item.lifeExpectancy = '';
          item.condition = '';
          item.disposal = '';
          item.dupEcnEqpmtReqstId = '';
        }
        this.requestService.verifyRequestForm();
      });
    } else {
      this.notificationService.errorMsg('Please enter a value for ecn.');
    }
  }

  private formatEcn(ecn): string {
    if (ecn.length >= 6) {
      return ecn;
    } else {
      return this.formatEcn(0 + ecn);
    }
  }

  private openVerifyDupEcn(requestId: string, index: number): void {
    this.ecnAlertIndex = index;
    this.duplicateRequestId = requestId;
    this.duplicateEcnMessageBox.showDialog();
  }

  public onAddCatalogSelection(item: any, selected: boolean, isPrimaryProduct: boolean, product: RequestedEquipment): void {
    if (selected) {
      this.requestService.addCatalogInfoToRequest(item, isPrimaryProduct, product, false);
      if (isPrimaryProduct) {
        this.nomenclature = product.deviceCode + ' - ' + product.nomenclature;
        this.manufacturer = product.manufacturer;
      } else {
        product.nomenclatureOpt = product.deviceCode + ' - ' + product.nomenclature;
        product.manufacturerOpt = product.manufacturer;
      }

      // Clears the results on the search
      if (isPrimaryProduct) {
        this.searchResults = [];
        this.searchingCatalog = false;
      } else {
        product.searchResults = [];
        product.searchingCatalog = false;
      }

      this.verifyEquipmentCriteria();
    } else {
      this.onClearCatalogItem(isPrimaryProduct, product);
    }
  }

  public onClearCatalogItem(isPrimaryProduct: boolean, product: RequestedEquipment): void {
    this.requestService.clearCatalogItem(isPrimaryProduct, product);
    if (isPrimaryProduct) {
      this.nomenclature = '';
      this.manufacturer = this.requestService.request.requestInformation.equipment.manufacturer;
    } else {
      product.nomenclatureOpt = '';
      product.manufacturerOpt = product.manufacturer;
    }

    if (isPrimaryProduct) {
      this.searchingCatalog = false;
    } else {
      product.searchingCatalog = false;
    }
  }

  public onClearList(isPrimaryProduct: boolean, product?: RequestedEquipment): void {
    if (isPrimaryProduct) {
      this.searchResults = [];
      this.searchText = '';
    } else {
      product.searchResults = [];
      product.searchText = '';
    }

    if (isPrimaryProduct) {
      this.searchingCatalog = false;
    } else {
      product.searchingCatalog = false;
    }

  }

  public duplicateEcnMessageBoxButtonClicked(value: string): void {
    if (value === 'Cancel') {
      this.clearDuplicateEcn();
    }
  }

  private clearDuplicateEcn(): void {
    this.requestService.request.requestInformation.replacedItems[this.ecnAlertIndex].ecn = '';
    this.requestService.request.requestInformation.replacedItems[this.ecnAlertIndex].name = '';
    this.requestService.request.requestInformation.replacedItems[this.ecnAlertIndex].acquisitionDate = null;
    this.requestService.request.requestInformation.replacedItems[this.ecnAlertIndex].lifeExpectancy = '';
    this.requestService.request.requestInformation.replacedItems[this.ecnAlertIndex].condition = '';
    this.requestService.request.requestInformation.replacedItems[this.ecnAlertIndex].disposal = '';
    this.requestService.request.requestInformation.replacedItems[this.ecnAlertIndex].comment = '';
    this.requestService.request.requestInformation.replacedItems[this.ecnAlertIndex].dupEcnEqpmtReqstId = '';
  }

  public setDeviceCodeAndNomenclature(devCdNomenclature: DeviceCodeNomenclatureOption,
                                      isPrimaryProduct: boolean, product: RequestedEquipment): void {
    if (!this.utilService.isNullOrEmpty(devCdNomenclature) && !this.utilService.isStringNullOrEmpty(devCdNomenclature.optionValue)) {
      product.deviceCode = devCdNomenclature.deviceCode;
      product.nomenclature = devCdNomenclature.nomenclature;
    } else {
      if (isPrimaryProduct) {
        this.nomenclature = '';
      } else {
        product.nomenclatureOpt = '';
      }

      product.deviceCode = '';
      product.nomenclature = '';
      if (product.isDeviceCodeLinkedToMec
        && this.utilService.isNullOrEmpty(this.requestService.request.requestInformation.equipment.mecRef)) {
        this.clearDeviceList(isPrimaryProduct, product);
      }
    }
    if (isPrimaryProduct) {
      this.requestService.buildModalityDocumentationList(product.deviceCode);
    }
  }

  public setManufacturer(manufacturer: EquipmentManufacturer,
                         isPrimaryProduct: boolean, product: RequestedEquipment): void {
    if (manufacturer) {
      if (manufacturer.organizationNm != null && manufacturer.organizationNm !== '') {
        product.manufacturer = manufacturer.organizationNm;
      } else {
        if (isPrimaryProduct) {
          this.manufacturer = manufacturer.organizationNm;
        } else {
          product.manufacturerOpt = manufacturer.organizationNm;
        }
        product.manufacturer = manufacturer.organizationNm;
      }
    } else {
      if (isPrimaryProduct) {
        this.manufacturer = '';
      } else {
        product.manufacturerOpt = '';
      }
      product.manufacturer = '';
    }
  }

  public loadMecDescriptions(): void {
    this.loadingMec = true;
    this.mecList = [];
    this.mecDataWrapperHasSelectedRow = false;
    this.requestApiService.getAllMinimumEssentialCharacteristics()
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.loadingMec = false; }))
      .subscribe(mecRecords => {
        this.mecList = mecRecords;
        if (this.mecDataWrapper) {
          this.mecDataWrapper.populateDataList(this.mecList);
        }
        if (!this.utilService.isNullOrEmpty(this.requestService.request.requestInformation.equipment.mecRef)
          && !this.utilService.isStringNullOrEmpty(this.requestService.request.requestInformation.equipment.mecRef.id)) {
          const mecId = this.requestService.request.requestInformation.equipment.mecRef.id;
          const selectedMec: MinimumEssentialCharacteristics = this.mecList.find(mec => mec.id === mecId);

          if (!this.utilService.isNullOrEmpty(selectedMec)) {
            this.mecList.filter(mec => mec.id === mecId).forEach(mec => mec['selected'] = true);
            this.mecDataWrapperHasSelectedRow = true;
          } else {
            this.requestService.request.requestInformation.equipment.mecRef = null;
            this.mecList.filter(mec => mec.id !== mecId).forEach(mec => mec['selected'] = false);
            this.mecDataWrapperHasSelectedRow = false;
          }
        }
        this.initiateLoadDevices();
      });
  }

  public onMecSelectedChange(mecId: string, selected: boolean): void {
    this.mecList.filter(mec => mec.id !== mecId).forEach(mec => mec['selected'] = false);
    if (selected) {
      this.mecDataWrapperHasSelectedRow = true;

      const selectedMec: MinimumEssentialCharacteristics = this.mecList.find(mec => mec.id === mecId);
      const mecRef: MinimumEssentialCharacteristicsRef = new MinimumEssentialCharacteristicsRef();
      mecRef.id = selectedMec.id;
      mecRef.jsn = selectedMec.jsn;
      mecRef.description = selectedMec.description;
      mecRef.nomenclature = selectedMec.nomenclature;
      this.requestService.request.requestInformation.equipment.mecRef = mecRef;
      this.requestService.request.requestInformation.equipment.characteristics = '';
      this.initiateLoadDevices();
    } else {
      this.mecDataWrapperHasSelectedRow = false;
      this.requestService.request.requestInformation.equipment.mecRef = null;
      this.requestService.request.requestInformation.equipment.characteristics = '';
      this.initiateLoadDevices();
    }
    this.verifyEquipmentCriteria();
  }

  public onClearMec(): void {
    this.mecList.forEach(mec => mec['selected'] = false);
    this.mecDataWrapperHasSelectedRow = false;
    this.requestService.request.requestInformation.equipment.mecRef = null;
    this.requestService.request.requestInformation.equipment.characteristics = '';
    this.initiateLoadDevices();
    this.verifyEquipmentCriteria();
  }

  public trackByMecId(index: number, mec: MinimumEssentialCharacteristics): string {
    return mec.id;
  }

  public trackByCatalogId(index: number, catalogRecord: CatalogItem): String {
    return catalogRecord.id;
  }

  public onView1691Details(event, jsn: string): void {
    event.preventDefault();
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_REQUEST_1691_DETAILS, {jsn: jsn});
  }

  public toggleDeviceCharacteristicsLink(isPrimaryProduct: boolean, product: RequestedEquipment): void {
    product.isDeviceCodeLinkedToMec = !product.isDeviceCodeLinkedToMec;
    this.initiateLoadDevices();
  }

  public refreshDataList(dataWrapper: LcDataWrapperComponent): void {
    // Have to clear out dataList, or the checkbox in Catalog Search won't be selected properly all the time
    dataWrapper.populateDataList([]);
  }
}
