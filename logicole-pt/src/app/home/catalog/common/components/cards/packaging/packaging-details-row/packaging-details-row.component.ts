import {AfterContentInit, AfterViewInit, Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {Item} from '../../../../../models/item.model';
import {UtilService} from '../../../../../../../services/util.service';
import {DropDownListsApiService} from '../../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {AbiUtilityApiService} from '../../../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service';
import {PackagingLabelsService} from '../../../../../services/packaging-labels/packaging-labels.service';
import {PackageUnitComponent} from '../package-unit/package-unit.component';
import {NotificationService} from '@lc-services/*';
import {ItemService} from '../../../../../item-management/services/item.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PackagingDetail} from '../../../../../models/packaging-detail.model';
import {CatalogPermissionsUtilityService} from '../../../../../services/catalog-permissions-utility/catalog-permissions-utility.service';

@Component({
  selector: 'lc-packaging-details-row',
  templateUrl: './packaging-details-row.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class PackagingDetailsRowComponent implements OnInit, OnChanges {
  @Input() public item: Item;
  @Input() public packagingDetailRowIndex: number;
  @Input() public displayMode: string;
  @Input() public isReadOnly: boolean;

  @Output() public displayModeChange: EventEmitter<string> = new EventEmitter<string>();

  @ViewChild('packageUnitComponent') public packageUnitComponent: PackageUnitComponent;
  @ViewChild('packageCubeComponent') public packageCubeComponent: PackageUnitComponent;
  @ViewChild('packageWeightComponent') public packageWeightComponent: PackageUnitComponent;
  @ViewChild('packageHeightComponent') public packageHeightComponent: PackageUnitComponent;
  @ViewChild('packageWidthComponent') public packageWidthComponent: PackageUnitComponent;
  @ViewChild('packageLengthComponent') public packageLengthComponent: PackageUnitComponent;

  public labels: any = {};
  public workingPackaging: PackagingDetail;
  public hasDuplicatePackagingUnitError: boolean = false;
  public hasDuplicatePackagingQuantityError: boolean = false;
  public hasRequiredFieldsMissing: boolean = false;
  public packagingQuantityNotGreaterThanZero: boolean = false;

  public duplicatePackagingUnit: string = '';
  public isOkayButtonDisabled: boolean = false;
  public isNsnManager: boolean = false;
  public currentDuplicateQuantityPackaging: string = '';
  public previousDuplicateQuantityPackaging: string = '';

  constructor(private utilService: UtilService,
              private abiUtilityApiService: AbiUtilityApiService,
              private itemService: ItemService,
              public dropDownListsApiService: DropDownListsApiService,
              public packagingLabelsService: PackagingLabelsService,
              public notificationService: NotificationService,
              public catalogPermissionsUtilityService: CatalogPermissionsUtilityService) {
    this.labels = this.utilService.deepCopy(this.packagingLabelsService.labels);
  }

  public ngOnInit() {
    this.workingPackaging = this.createNewPackagingRecord();
    this.isNsnManager = this.catalogPermissionsUtilityService.isNsnManager();
  }

  public ngOnChanges(changes: SimpleChanges) {
    for (const propName in changes) {
      if (propName === 'displayMode') {
        if (this.displayMode.toLowerCase() === 'add') {
          this.workingPackaging = this.createNewPackagingRecord();
        } else {
          this.workingPackaging = this.utilService.deepCopy(this.item?.packaging[this.packagingDetailRowIndex]);
          if (this.displayMode.toLowerCase() === 'view') {
            this.isReadOnly = true;
          }
        }
      }
    }
  }

  public onAddEditConfirmClicked(): void {
    this.clearErrors();
    this.validateRequiredFields();
    this.validateQuantitiesGreaterThanZero();
    this.validatePackageUnitNotDuplicate();
    this.validatePackageQuantityNotDuplicate();

    if (this.componentHasErrors()) {
      this.notificationService.errorMsgWithHtml(this.buildErrorMessage(), 'Cannot add record with validation errors.');
      return;
    }

    if (this.displayMode === 'add') {
      this.item.packaging.push(this.workingPackaging);
      this.onPackageUnitChanged(this.workingPackaging.packageUnit);
      this.onPackageQuantityChanged(this.workingPackaging.packageQuantity);
    } else {
      const editObj = this.item.packaging[this.packagingDetailRowIndex];
      editObj.enterprisePackageIdentifier = this.workingPackaging.enterprisePackageIdentifier;
      editObj.gtin = this.workingPackaging.gtin;
      editObj.packageUnit = this.workingPackaging.packageUnit;
      editObj.packageQuantity = this.workingPackaging.packageQuantity;
      editObj.gudidIdentifierType = this.workingPackaging.gudidIdentifierType;
      editObj.packageUnitText = this.workingPackaging.packageUnitText;
      editObj.packageUnitDescription = this.workingPackaging.packageUnitDescription;
      editObj.doseOrUseCount = this.workingPackaging.doseOrUseCount;
      editObj.innerPackMultiple = this.workingPackaging.innerPackMultiple;
      editObj.otherPackageIdentifiers = this.workingPackaging.otherPackageIdentifiers;
      editObj.barcodes = this.workingPackaging.barcodes;
      editObj.nsn = this.workingPackaging.nsn;

      editObj.gudidIdentifierType = this.workingPackaging.gudidIdentifierType;
      editObj.packCubeUomCd = this.workingPackaging.packCubeUomCd;

      editObj.packCubeVol = this.workingPackaging.packCubeVol;
      editObj.packLengthDm = this.workingPackaging.packLengthDm;
      editObj.packLengthUomCd = this.workingPackaging.packLengthUomCd;
      editObj.packGrossWeight = this.workingPackaging.packGrossWeight;
      editObj.packGrossWeightUomCd = this.workingPackaging.packGrossWeightUomCd;
      editObj.packHeightDm = this.workingPackaging.packHeightDm;
      editObj.packHeightUomCd = this.workingPackaging.packHeightUomCd;
      editObj.packWidthDm = this.workingPackaging.packWidthDm;
      editObj.packWidthUomCd = this.workingPackaging.packWidthUomCd;
    }
    this.abiUtilityApiService.sortPackagingModel(this.item.packaging);

    // validate this after record added or edited
    // this.validatePackageQuantities();

    this.displayMode = '';
    this.displayModeChange.emit(this.displayMode);
    this.workingPackaging = this.createNewPackagingRecord();
  }

  public onAddEditCancelClicked(): void {
    this.displayMode = '';
    this.displayModeChange.emit(this.displayMode);
  }

  public onCloseButtonClicked(): void {
    this.displayMode = '';
    this.displayModeChange.emit(this.displayMode);
  }

  public onPackageQuantityChanged(newQuantity: number): void {
    this.clearErrors();
  }

  public onPackageUnitChanged(newUnit: string): void {
    this.clearErrors();
  }

  public validatePackageUnitNotDuplicate() {
    this.hasDuplicatePackagingUnitError = false;
    this.isOkayButtonDisabled = false;

    if (this.workingPackaging.packageUnit === null) {
      this.isOkayButtonDisabled = true;
      return;
    }

    const pkgIdx: number = (this.displayMode.toLowerCase() === 'add') ? this.item.packaging.length
      : this.packagingDetailRowIndex;
    const packagingRowCount: number = this.item.packaging.length;

    if (packagingRowCount === 0) {
      return;
    }

    const newUnitLowerCase: string = this.workingPackaging.packageUnit.toLowerCase();
    for (let i = 0; i < packagingRowCount; i++) {
      if ((this.displayMode.toLowerCase() === 'edit') && (i === this.packagingDetailRowIndex)) {
        continue;
      }
      const currentUnit: string = this.item.packaging[i].packageUnit.toLowerCase();
      if (currentUnit === newUnitLowerCase) {
        this.hasDuplicatePackagingUnitError = true;
        this.duplicatePackagingUnit = this.workingPackaging.packageUnitText + ' (' + this.workingPackaging.packageUnit + ')';
        break;
      }
    }
  }

  public validatePackageQuantityNotDuplicate() {
    this.hasDuplicatePackagingQuantityError = false;
    this.isOkayButtonDisabled = false;

    if (this.workingPackaging.packageUnit === null) {
      this.isOkayButtonDisabled = true;
      return;
    }

    const pkgIdx: number = (this.displayMode.toLowerCase() === 'add') ? this.item.packaging.length
      : this.packagingDetailRowIndex;
    const packagingRowCount: number = this.item.packaging.length;

    if (packagingRowCount === 0) {
      return;
    }

    const newQuantity: number = this.workingPackaging.packageQuantity;
    for (let i = 0; i < packagingRowCount; i++) {
      if ((this.displayMode.toLowerCase() === 'edit') && (i === this.packagingDetailRowIndex)) {
        continue;
      }
      const currentQuantity: number = this.item.packaging[i].packageQuantity;
      if (currentQuantity === newQuantity) {
        this.currentDuplicateQuantityPackaging = this.workingPackaging.packageUnitText + ' of ' + this.workingPackaging.packageQuantity;
        this.previousDuplicateQuantityPackaging = this.item.packaging[i].packageUnitText + ' of ' + this.item.packaging[i].packageQuantity;
        this.hasDuplicatePackagingQuantityError = true;
      }
    }
  }

  public validateRequiredFields(): void {
    this.hasRequiredFieldsMissing = false;
    if ((this.utilService.isNullOrEmpty(this.workingPackaging.packageUnit)) ||
      (this.workingPackaging.packageQuantity === null)) {
      this.hasRequiredFieldsMissing = true;
    }
  }

  public validateQuantitiesGreaterThanZero(): void {
    this.packagingQuantityNotGreaterThanZero = false;
    if ((this.workingPackaging.packageQuantity !== null) && (this.workingPackaging.packageQuantity <= 0)) {
      this.packagingQuantityNotGreaterThanZero = true;
    }
  }

  public onEnterprisePackageIdentifierChanged(): void {
    this.workingPackaging.enterprisePackageIdentifier = this.workingPackaging.enterprisePackageIdentifier.toUpperCase();
  }

  private clearErrors(): void {
    this.hasDuplicatePackagingUnitError = false;
    this.hasRequiredFieldsMissing = false;
    this.packagingQuantityNotGreaterThanZero = false;
    this.hasDuplicatePackagingQuantityError = false;
  }

  private createNewPackagingRecord(): PackagingDetail {
    return this.itemService.createNewPackagingRecord();
  }

  private componentHasErrors(): boolean {
    let hasErrors: boolean = false;
    if (this.hasDuplicatePackagingUnitError) {
      hasErrors = true;
    } else if (this.hasDuplicatePackagingQuantityError) {
      hasErrors = true;
    } else if (this.hasRequiredFieldsMissing) {
      hasErrors = true;
    } else if (this.packagingQuantityNotGreaterThanZero) {
      hasErrors = true;
    } else if (!this.packageUnitComponent.isValid()) {
      hasErrors = true;
    } else if (!this.packageCubeComponent.isValid()) {
      hasErrors = true;
    } else if (!this.packageHeightComponent.isValid()) {
      hasErrors = true;
    } else if (!this.packageLengthComponent.isValid()) {
      hasErrors = true;
    } else if (!this.packageWeightComponent.isValid()) {
      hasErrors = true;
    } else if (!this.packageWidthComponent.isValid()) {
      hasErrors = true;
    }
    return hasErrors;
  }

  private buildErrorMessage(): string {
    const messages: Array<string> = [];
    if (this.hasDuplicatePackagingUnitError) {
      messages.push('Packaging Unit must be unique for each row of packaging.</b><br/>' +
        'Unit <b>\'' + this.duplicatePackagingUnit + '\'</b> is not unique.');
    }
    if (this.hasDuplicatePackagingQuantityError) {
      messages.push('Packaging Quantity for <b>\'' + this.currentDuplicateQuantityPackaging +
        '\'</b> must be larger than previous level packaging quantity for ' +
        '< b >\'' + this.previousDuplicateQuantityPackaging + '\'</b>.');
    }
    if (this.hasRequiredFieldsMissing) {
      messages.push('Packaging Unit and Packaging Quantity must be specified.');
    }
    if (this.packagingQuantityNotGreaterThanZero) {
      messages.push('Packaging Quantity must be greater than 0.');
    }

    if (!this.packageUnitComponent.isValid()) {
      messages.concat(this.packageUnitComponent.getValidationErrors());
    }
    if (!this.packageCubeComponent.isValid()) {
      messages.push(...this.packageCubeComponent.getValidationErrors());
    }
    if (!this.packageHeightComponent.isValid()) {
      messages.push(...this.packageHeightComponent.getValidationErrors());
    }
    if (!this.packageLengthComponent.isValid()) {
      messages.push(...this.packageLengthComponent.getValidationErrors());
    }
    if (!this.packageWeightComponent.isValid()) {
      messages.push(...this.packageWeightComponent.getValidationErrors());
    }
    if (!this.packageWidthComponent.isValid()) {
      messages.push(...this.packageWidthComponent.getValidationErrors());
    }

    let errorHtml: string = '';
    if (messages.length > 0) {
      errorHtml = '<ul>';
      messages.forEach((msg) => {
        errorHtml += '<li>' + msg + '</li>';
      });
      errorHtml += '</ul>';
    }
    return errorHtml;
  }
}
