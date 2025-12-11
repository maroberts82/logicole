import {AfterViewChecked, ChangeDetectorRef, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {AssetService} from '../../../asset-management/services/asset.service';
import {NgForm} from '@angular/forms';
import {map, takeUntil, tap} from 'rxjs/operators';
import {RouteMedicalEquipmentConstants} from '../../constants/route-medical-equipment.constants';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {Item} from '../../../../catalog/models/item.model';
import {mapOrgRefIdAndName} from '../../../../real-property/common/real-property-utils';
import {Asset} from '../../../asset-management/models/asset.model';
import {MedicalEquipmentSystem} from '../../models/medical-equipment-system.model';
import {MedicalEquipmentGeneralInformation} from '../../models/medical-equipment-general-information.model';
import {MEEquipmentType} from '../../models/me-equipment-type.model';
import {TransactionReasonRef} from '../../models/transaction-reason-ref.model';
import {CustodianRef} from '../../../custodian/models/custodian-ref.model';
import {ButtonTypeEnum, LcMessageBox2Component} from '@lc-common-components';
import {MedicalEquipmentGainDTO} from '../../models/medical-equipment-gain-dto.model';
import {AssetManagementBulkUpdateService} from '../../../asset-management/services/asset-management-bulk-update.service';
import {ManufacturerRef} from '../../../classification/manufacturer/models/manufacturer-ref.model';
import {CommodityCodeRef} from '../../../../catalog/models/commodity-code-ref.model';
import {FundCodeRef} from '../../../../finance/models/fund-code-ref.model';
import {AssetRef} from '../../../asset-management/models/asset-ref.model';
import {TextValue} from '../../../../../models/text-value.model';
import {isAfter, isBefore} from 'ngx-bootstrap/chronos';

@Component({
  selector: 'lc-medical-equipment-new',
  templateUrl: './medical-equipment-new.component.html',
  styleUrls: []
})
export class MedicalEquipmentNewComponent implements OnInit , OnDestroy , AfterViewChecked {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private PRODUCT_MSG: string = 'Product is a required field.';

  public isAccumulatedDepreciationActive: boolean = true;
  public isLoadingAcquisitionFundCodeList: boolean = false;
  public isLoadingCustomer: boolean = false;
  public isLoadingFundCategoryList: boolean = false;
  public isLoadingMEEquipmentTypes: boolean = false;
  public isLoadingManufacturerRefs: boolean = false;
  public isLoadingReasons: boolean = false;
  public isLoadingSystemECNList: boolean = false;
  public showContractPoNum = false;
  public showReturnDate: boolean = false;
  public showSystemECNList: boolean = false;
  public showReceivedFromDocument: boolean = false;

  public maxDate: Date = new Date();
  public minDate: Date = new Date();

  public equipmentPosition: number = 0;
  public quantity: number = 1;

  public EQUIPMENT_COMMODITY_TYPE: string = 'Equipment';
  public remarks: string = '';
  public selectedEquipmentType: string = 'Individual';
  public selectedSystemECN: string = '';

  public acquisitionFundCodeList: Array<FundCodeRef> = [];
  public customers: OrganizationRef[] = [];
  public fundCategoryList: Array<CommodityCodeRef> = [];
  public manufacturerRefOptions: ManufacturerRef[] = [];
  public meEquipmentTypes: MEEquipmentType[] = [];
  public selectedItem: Item = null;
  public selectedTransactionReason: TransactionReasonRef = null;
  public systemECNOptions: TextValue[] = [];
  public systemECNs: AssetRef[] = [];
  public transactionReasons: TransactionReasonRef[] = [];

  @ViewChild('confirmGainMessageBox', { static: true })
  public confirmGainMessageBox: LcMessageBox2Component;
  public confirmGainMessageBoxConfiguration: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    showLargeModal: false
  };

  @ViewChild('capitalLeasedGainMessageBox', { static: true })
  public capitalLeasedGainMessageBox: LcMessageBox2Component;
  public capitalLeasedGainMessageBoxConfiguration: MessageBoxConfiguration = {
    showButtons: 'showCloseButton',
    showLargeModal: true
  };

  @ViewChild('operatingLeasedGainMessageBox', { static: true })
  public operatingLeasedGainMessageBox: LcMessageBox2Component;
  public operatingLeasedGainMessageBoxConfiguration: MessageBoxConfiguration = {
    showButtons: 'showCloseButton',
    showLargeModal: true
  };

  @ViewChild('newMedicalEquipmentForm') public newMedicalEquipmentForm: NgForm;

  constructor(public assetService: AssetService,
              public medicalEquipmentService: MedicalEquipmentService,
              private assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              private cdr: ChangeDetectorRef,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
    this.minDate.setDate(this.minDate.getDate() + 1);
  }

  public ngOnInit() {
    this.initializeMedicalEquipment();
    this.getEquipmentCustomers();
    this.loadMEEquipmentTypes();
    this.loadTransactionReasons();
    this.loadFundCategoryList(this.EQUIPMENT_COMMODITY_TYPE);
    this.loadAcquisitionFundCodeList();
    this.loadManufacturerRefs();
    this.loadSystemECNList();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngAfterViewChecked(): void {
    this.cdr.detectChanges();
  }

  public getEquipmentCustomers(): void {
    this.isLoadingCustomer = true;
    this.medicalEquipmentService.getEquipmentCustomers()
      .pipe(tap(() => this.isLoadingCustomer = false),
        takeUntil(this.destroy$))
      .subscribe(customers => {
        this.customers = customers;
        this.customers.forEach(customer => {
          customer.orgIdAndName = mapOrgRefIdAndName(customer);
        });
        this.customers = this.utilService.sortByName(this.customers, 'orgIdAndName');
      });
  }

  public initializeMedicalEquipment(): void {
    this.medicalEquipmentService.selectedEquipments = [];
    this.intializeECN();
    this.medicalEquipmentService.selectedEquipment = this.medicalEquipmentService.selectedEquipments[0];
    this.equipmentPosition = 0;
  }

  public onAcquisitionDateChange(date: Date): void {
    if (date && isAfter(date, this.maxDate, 'date')) {
      date = this.maxDate;
      this.medicalEquipmentService.selectedEquipment.acquisitionInformation.acquisitionDate = date;
    }
    if (this.equipmentPosition === 0) {
      for (let i = 1; i < this.medicalEquipmentService.selectedEquipments.length; i++) {
        this.medicalEquipmentService.selectedEquipments[i].acquisitionInformation.acquisitionDate = date;
      }
    }
  }

  public onAcquisitionFundChange(fundCodeRef: FundCodeRef): void {
    if (this.equipmentPosition === 0) {
      for (let i = 1; i < this.medicalEquipmentService.selectedEquipments.length; i++) {
        this.medicalEquipmentService.selectedEquipments[i].medicalEquipmentAsset.generalInformation.acquisitionFundCodeRef = fundCodeRef;
        this.medicalEquipmentService.selectedEquipments[i].medicalEquipmentAsset.generalInformation.acquisitionFundCodeRef.codeAndDescription = fundCodeRef.code + ' - ' + fundCodeRef.description;
      }
    }
  }

  public onConfirmGain(buttonType: ButtonTypeEnum): void {
    if (buttonType === ButtonTypeEnum.Yes) {
      const medicalEquipmentGainDTO: MedicalEquipmentGainDTO = {
        assetList: this.medicalEquipmentService.selectedEquipments,
        transactionReasonId: this.selectedTransactionReason.id,
        remarks: this.remarks
      }
      this.medicalEquipmentService.gainMedicalEquipment(medicalEquipmentGainDTO)
        .pipe(takeUntil(this.destroy$))
        .subscribe(assets => {
          if (assets) {
            const ecnList: string = assets.map(asset => asset.identifier).join(', ');
            this.confirmGainMessageBox.hideDialog();
            this.notificationService.successMsg('Equipment gained with ECN: ' + ecnList);
            if (assets.length === 0) {
              this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS,
                {'id': assets[0].id}, true);
            } else {
              this.assetManagementBulkUpdateService.selectedMEs = assets.map(asset => {
                return {
                  assetType: asset.assetType,
                  assetProduct: asset.assetProduct,
                  id: asset.id,
                  identifier: asset.identifier,
                  isActive: asset.isActive,
                  managedByNodeRef: asset.managedByNodeRef,
                  medicalEquipmentAsset: asset.medicalEquipmentAsset,
                  nomenclatureRef: asset.nomenclatureRef,
                  selected: true,
                  nomenclatureFormatted: asset.nomenclatureRef.nomenclatureCode + ' - ' + asset.nomenclatureRef.nomenclatureText
                }
              });
              this.medicalEquipmentService.currentMEPosition = 0;
              this.medicalEquipmentService.gotoMEDetails(this.assetManagementBulkUpdateService.selectedMEs[0].id);
            }
          }
        });
    } else {
      this.confirmGainMessageBox.hideDialog();
    }
  }

  public onContractPurchaseOrderNumberChange(contractPurchaseOrderNumber: string): void {
    this.medicalEquipmentService.selectedEquipments.forEach(asset => {
      asset.medicalEquipmentAsset.generalInformation.contractPurchaseOrderNumber = contractPurchaseOrderNumber;
    });
  }

  public onCustomerChange(customerRef: OrganizationRef): void {
    if (this.equipmentPosition === 0) {
      for (let i = 1; i < this.medicalEquipmentService.selectedEquipments.length; i++) {
        this.medicalEquipmentService.selectedEquipments[i].medicalEquipmentAsset.customerRef = customerRef;
      }
    }
  }

  public onEquipmentTypeChange(type: MEEquipmentType) {
    this.medicalEquipmentService.selectedEquipments.forEach(asset => {
      asset.medicalEquipmentAsset.system.systemEquipmentControlNumber = null;
    });

    if (!type) {
      this.selectedEquipmentType = '';
      this.medicalEquipmentService.selectedEquipments.forEach(asset => {
        asset.medicalEquipmentAsset.system.systemType = '';
      });
      this.showSystemECNList = false;
    } else {
      this.selectedEquipmentType = type.text;
      this.medicalEquipmentService.selectedEquipments.forEach(asset => {
        asset.medicalEquipmentAsset.system.systemType = type.text;
      });
      this.showSystemECNList = type.text === 'Component';
    }
  }

  public onFundCategoryChange(commodityCodeRef: CommodityCodeRef): void {
    if (this.equipmentPosition === 0) {
      for (let i = 1; i < this.medicalEquipmentService.selectedEquipments.length; i++) {
        this.medicalEquipmentService.selectedEquipments[i].medicalEquipmentAsset.generalInformation.commodityCodeRef = commodityCodeRef;
      }
    }
  }

  public onGoBack(): void {
    this.navigationService.back();
  }

  public onItemChange(item: Item): void {
    this.selectedItem = item;
    if (item) {
      this.medicalEquipmentService.selectedEquipments.forEach(asset => {
        asset.itemRef.id = item.id;
        asset.medicalEquipmentAsset.generalInformation.nameplateManufacturer = item.manufacturer;
      });
    } else {
      this.medicalEquipmentService.selectedEquipments.forEach(asset => {
        asset.itemRef.id = '';
        asset.medicalEquipmentAsset.generalInformation.nameplateManufacturer = '';
      });
    }
  }

  public onManufacturerChange(manufacturerRef: ManufacturerRef): void {
    if (this.equipmentPosition === 0) {
      for (let i = 1; i < this.medicalEquipmentService.selectedEquipments.length; i++) {
        this.medicalEquipmentService.selectedEquipments[i].medicalEquipmentAsset.generalInformation.manufacturerRef = manufacturerRef;
      }
    }
  }

  public onNameplateManufacturerChange(value: string): void {
    if (this.equipmentPosition === 0) {
      for (let i = 1; i < this.medicalEquipmentService.selectedEquipments.length; i++) {
        this.medicalEquipmentService.selectedEquipments[i].medicalEquipmentAsset.generalInformation.nameplateManufacturer = value;
      }
    }
  }

  public onNameplateModelChange(value: string): void {
    if (this.equipmentPosition === 0) {
      for (let i = 1; i < this.medicalEquipmentService.selectedEquipments.length; i++) {
        this.medicalEquipmentService.selectedEquipments[i].medicalEquipmentAsset.generalInformation.nameplateModelNumber = value;
      }
    }
  }

  public onPageChanged(index: number): void {
    this.equipmentPosition = index;
    this.medicalEquipmentService.selectedEquipment = this.medicalEquipmentService.selectedEquipments[this.equipmentPosition];
    this.isAccumulatedDepreciationActive = this.medicalEquipmentService.selectedEquipment.acquisitionInformation.acquisitionCost >= 250000;
  }

  public onQuantityChanged(): void {
    if (this.quantity > 0) {
      if (this.quantity > 750) {
        this.quantity = 750;
      }
      if (this.medicalEquipmentService.selectedEquipments.length < this.quantity) {
        for (let i = this.medicalEquipmentService.selectedEquipments.length; i < this.quantity; i ++) {
          this.addECN();
        }
      } else {
        this.medicalEquipmentService.selectedEquipments = this.medicalEquipmentService.selectedEquipments.slice(0, this.quantity);
        if ((this.equipmentPosition + 1) > this.quantity) {
          this.onPageChanged(this.quantity - 1);
        }
      }
    } else {
      this.medicalEquipmentService.selectedEquipments = this.medicalEquipmentService.selectedEquipments.slice(0,1);
      this.onPageChanged(0);
    }
  }

  public onReceivedFromDocumentChange(value: string) {
    if (this.equipmentPosition == 0) {
      for (let i = 1; i < this.medicalEquipmentService.selectedEquipments.length; i++) {
        this.medicalEquipmentService.selectedEquipments[i].medicalEquipmentAsset.generalInformation.receivedFromDocumentNumber = value;
      }
    }
  }

  public onReturnDateChange(date: Date): void {
    const minDate = this.utilService.getFutureDate(0, 0, 1);
    if (date && isBefore(date, minDate, 'date')) {
      date = minDate;
    }
    this.medicalEquipmentService.selectedEquipments.forEach(asset => {
      asset.medicalEquipmentAsset.generalInformation.returnDate = date;
    });
  }

  public onSave(): void {
    if (this.gainIsValid()) {
      if (this.validateECNs()) {
        this.confirmGainMessageBox.showDialog();
      }
    }
  }

  public onSystemEquipmentControlNumberChange(selectedSystem: TextValue) {
    if (selectedSystem) {
      this.selectedSystemECN = selectedSystem.value;
      this.medicalEquipmentService.selectedEquipments.forEach(asset => {
        asset.medicalEquipmentAsset.system.systemEquipmentControlNumber = selectedSystem.value;
      });
    }
  }

  public onTransactionReasonChange(selectedReason: TransactionReasonRef) {
    this.showContractPoNum = false;
    this.showReturnDate = false;
    this.showReceivedFromDocument = false;
    if (selectedReason) {
      switch (selectedReason.reasonCode) {
        case 'BEG': // BORROWED EQUIPMENT, GOVERNMENT
        case 'BEN': // BORROWED EQUIPMENT, NON-GOVERNMENT
        case 'UTG': // USER TEST
          this.showReturnDate = true;
          break;
        case 'CEG': // CAPITAL LEASED EQUIPMENT
          this.capitalLeasedGainMessageBox.showDialog();
          this.showContractPoNum = true;
          this.showReturnDate = true;
          break;
        case 'CFP': // CENTRALLY FUNDED PURCHASE
        case 'CPT': // COST PER TEST
        case 'IOM': // INITIAL OUTFITTING FROM MILCON
          this.showContractPoNum = true;
          this.showReceivedFromDocument = true;
          break;
        case 'LEG': // OPERATING LEASED EQUIPMENT
          this.operatingLeasedGainMessageBox.showDialog();
          this.showContractPoNum = true;
          this.showReturnDate = true;
        case 'REG': // RESEARCH/GRANT EQUIPMENT
          this.showReturnDate = true;
          this.showContractPoNum = true;
          break;
        default:
          this.showReturnDate = false;
      }
    } else {
      this.showContractPoNum = false;
      this.showReturnDate = false;
    }
  }

  public setIsAccumulatedDepreciationActive(acquisitionCost: number): void {
    if (acquisitionCost >= 250000) {
      this.isAccumulatedDepreciationActive = true;
      this.medicalEquipmentService.selectedEquipment.acquisitionInformation.accumulatedDepreciation = 0;
    } else {
      this.medicalEquipmentService.selectedEquipment.acquisitionInformation.accumulatedDepreciation = null;
      this.isAccumulatedDepreciationActive = false;
    }

    if (this.equipmentPosition === 0) {
      for (let i = 1; i < this.medicalEquipmentService.selectedEquipments.length; i++) {
        this.medicalEquipmentService.selectedEquipments[i].acquisitionInformation.acquisitionCost = acquisitionCost;
        if (!this.isAccumulatedDepreciationActive) {
          this.medicalEquipmentService.selectedEquipments[i].acquisitionInformation.accumulatedDepreciation = null;
        } else {
          this.medicalEquipmentService.selectedEquipments[i].acquisitionInformation.accumulatedDepreciation = 0;
        }
      }
    }
  }

  private addECN(): void {
    const asset: Asset = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipments[0]);
    asset.medicalEquipmentAsset.generalInformation.manufacturerSerial = '';
    this.medicalEquipmentService.selectedEquipments.push(asset);
  }

  private gainIsValid(): boolean {
    let isValid: boolean = true;
    let pos = 0;
    let msg = '';
    let errorList = '';

    if (this.newMedicalEquipmentForm.invalid && !this.selectedItem) {
      errorList = this.utilService.getFormValidationError(this.newMedicalEquipmentForm);
      pos = errorList.indexOf('</ul>');
      msg = errorList.substring(0, pos) + '<li>' + this.PRODUCT_MSG + '</li></ul>'
      this.notificationService.errorMsgWithHtml(msg);
      isValid = false;
    } else if (this.newMedicalEquipmentForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newMedicalEquipmentForm));
      isValid = false;
    } else {
      if (!this.selectedItem) {
        this.notificationService.errorMsg(this.PRODUCT_MSG);
        isValid = false;
      }
    }

    return isValid;
  }

  private intializeECN(): void {
    const asset: Asset = new Asset();
    asset.medicalEquipmentAsset.system = new MedicalEquipmentSystem();
    asset.medicalEquipmentAsset.generalInformation = new MedicalEquipmentGeneralInformation();
    asset.medicalEquipmentAsset.custodianRef = new CustodianRef();
    asset.assetType = 'Medical Equipment';
    asset.additionalInformation = null;
    asset.medicalEquipmentAsset.customerRef = null;
    asset.acquisitionInformation.accumulatedDepreciation = 0;
    asset.medicalEquipmentAsset.generalInformation.commodityCodeRef = null;
    asset.medicalEquipmentAsset.generalInformation.acquisitionFundCodeRef = null;
    asset.medicalEquipmentAsset.generalInformation.manufacturerRef = null;
    if (this.selectedItem) {
      asset.itemRef.id = this.selectedItem.id;
      asset.medicalEquipmentAsset.generalInformation.nameplateManufacturer = this.selectedItem.manufacturer;
    } else {
      asset.itemRef.id = '';
      asset.medicalEquipmentAsset.generalInformation.nameplateManufacturer = '';
    }
    asset.medicalEquipmentAsset.system.systemEquipmentControlNumber = this.selectedSystemECN;
    asset.medicalEquipmentAsset.system.systemType = this.selectedEquipmentType;
    this.medicalEquipmentService.selectedEquipments.push(asset);
  }

  private loadAcquisitionFundCodeList(): void {
    this.isLoadingAcquisitionFundCodeList = true;
    this.medicalEquipmentService.getFundCodeRefsByService()
      .pipe(
        takeUntil(this.destroy$),
        map(response => this.utilService.sortByName(response, 'code')),
        tap(_ => this.isLoadingAcquisitionFundCodeList = false)
      )
      .subscribe((fundCodeRefs: Array<FundCodeRef>) => {
        fundCodeRefs.forEach(fundCodeRef => {
          fundCodeRef.codeAndDescription = [fundCodeRef.code, fundCodeRef.description].filter(Boolean).join(' - ');
        });
        this.acquisitionFundCodeList = this.utilService.sortByName(fundCodeRefs, 'codeAndDescription');
      });
  }

  private loadFundCategoryList(commodityType: string): void {
    this.isLoadingFundCategoryList = true;
    this.medicalEquipmentService.getCommodityRefsByCommodityTypeAndService(commodityType)
      .pipe(
        takeUntil(this.destroy$),
        tap(_ => this.isLoadingFundCategoryList = false)
      )
      .subscribe((commodityCodeRefs: Array<CommodityCodeRef>) => {
        this.fundCategoryList = this.utilService.sortByName(commodityCodeRefs, 'commodityClassName');
      });
  }

  private loadManufacturerRefs(): void {
    this.isLoadingManufacturerRefs = true;
    this.medicalEquipmentService.getManufacturersBySiteAndAgency()
      .pipe(
        takeUntil(this.destroy$),
        tap(_ => this.isLoadingManufacturerRefs = false)
      )
      .subscribe((manufacturerRefs: Array<ManufacturerRef>) => {
        this.manufacturerRefOptions = manufacturerRefs;
        this.manufacturerRefOptions.forEach(manufacturer => {
          manufacturer.manufacturerNameCode = MedicalEquipmentNewComponent.mapManufacturerNameCode(manufacturer);
        });
        this.manufacturerRefOptions = this.utilService.sortByName(this.manufacturerRefOptions, 'manufacturerNameCode');
      });
  }

  private loadMEEquipmentTypes() {
    this.isLoadingMEEquipmentTypes = true;
    this.medicalEquipmentService.getMEEquipmentTypes().pipe(
      tap(() => this.isLoadingMEEquipmentTypes = false),
      takeUntil(this.destroy$)).subscribe(types => {
      this.meEquipmentTypes = this.utilService.sortByName(types, 'text');
    });
  }

  private loadSystemECNList() {
    this.isLoadingSystemECNList = true;
    this.medicalEquipmentService.getSystemECNList().pipe(
      tap(() => this.isLoadingSystemECNList = false),
      takeUntil(this.destroy$)).subscribe(types => {
      this.systemECNs = this.utilService.sortByName(types, 'identifier');
      this.systemECNOptions = this.systemECNs.map(ecn => {
        return {
          text: 'ECN: ' + ecn.identifier + ' - Nomenclature: ' + ecn.nomenclatureRef.nomenclatureText,
          value: ecn.identifier
        };
      });
    });
  }

  private loadTransactionReasons() {
    this.isLoadingReasons = true;
    this.medicalEquipmentService.getTransactionReasonsByCode('IGE').pipe(
      tap(
        () => this.isLoadingReasons = false),
      takeUntil(this.destroy$)).subscribe(reasons => {
      this.transactionReasons = this.utilService.sortByName(reasons, 'reasonText');
    });
  }

  private static mapManufacturerNameCode(manufacturer: ManufacturerRef): string {
    let manufacturerNameCode: string = '';

    if (manufacturer) {
      manufacturerNameCode = manufacturer.manufacturerCode ? `${manufacturer.manufacturerName} - ${manufacturer.manufacturerCode}` : `${manufacturer.manufacturerName}`;
    }

    return manufacturerNameCode
  }

  private validateECNs(): boolean {
    let invalidECNs: number[] = [];
    let isValid: boolean = true;
    for (let i = 0; i < this.medicalEquipmentService.selectedEquipments.length; i ++) {
      const equipment: Asset = this.medicalEquipmentService.selectedEquipments[i];
      if (!equipment.medicalEquipmentAsset.customerRef || !equipment.acquisitionInformation.acquisitionCost || !equipment.medicalEquipmentAsset.generalInformation.manufacturerRef
        || !equipment.medicalEquipmentAsset.generalInformation.commodityCodeRef || !equipment.medicalEquipmentAsset.generalInformation.acquisitionFundCodeRef
        || this.utilService.isStringNullOrEmpty(equipment.medicalEquipmentAsset.generalInformation.nameplateManufacturer)
        || this.utilService.isStringNullOrEmpty(equipment.medicalEquipmentAsset.generalInformation.nameplateModelNumber)
        || this.utilService.isStringNullOrEmpty(equipment.medicalEquipmentAsset.generalInformation.manufacturerSerial)
        || (this.showReceivedFromDocument && this.utilService.isStringNullOrEmpty(equipment.medicalEquipmentAsset.generalInformation.receivedFromDocumentNumber))) {
        invalidECNs.push(i + 1);
      }
    }
    if (invalidECNs.length > 0) {
      this.notificationService.errorMsg('Missing Gain Details information for Equipment: ' + invalidECNs.join(', '))
      isValid = false;
    }
    return isValid;
  }
}
