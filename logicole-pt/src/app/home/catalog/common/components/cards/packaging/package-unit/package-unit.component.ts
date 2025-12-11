import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {Item} from '../../../../../models/item.model';
import {PackageUnitApiService} from '../../../../../services/package-unit-api/package-unit-api.service';
import {UtilService} from '../../../../../../../services/util.service';
import {PackagingLabelsService} from '../../../../../services/packaging-labels/packaging-labels.service';

@Component({
  selector: 'lc-package-unit',
  templateUrl: './package-unit.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class PackageUnitComponent implements OnInit {
  public PACKAGE_UNIT_MODE: string = 'PACKAGEUNIT';
  public SIZE_MODE: string = 'SIZE';
  public WEIGHT_MODE: string = 'WEIGHT';

  @Input() public inputId: string;
  @Input() public isReadOnly: boolean;
  @Input() public isEditable: boolean = true;
  @Input() public isRequired: boolean;
  @Input() public label: string;
  @Input() public mode: string;  // valid modes are: packUnit, size, and weight
  @Input() public unit: string;
  @Input() public unitText: string;
  @Input() public quantity: number;
  @Input() public tooltip: string;
  @Input() public minimumUnitQuantity: number = 0;
  @Input() public maximumUnitQuantity: number = 99999.999;
  @Output() public unitChange: EventEmitter<string> = new EventEmitter<string>();
  @Output() public unitTextChange: EventEmitter<string> = new EventEmitter<string>();
  @Output() public quantityChange: EventEmitter<number> = new EventEmitter<number>();

  public unitAmountText: string;
  public showPanel: boolean;
  public unitList: Array<string>;
  public quantityNotGreaterThanZero: boolean = false;
  public missingUnitOrQuantity: boolean = false;
  public quantityIsInvalid: boolean = false;

  public missingUnitOrQuantityMessage: string = '';
  public quantityNotGreaterThanZeroMessage: string = '';
  public quantityIsInvalidMessage: string = '';
  public labels: any = {};

  constructor(private packageUnitApiService: PackageUnitApiService,
              private utilService: UtilService,
              private packagingLabelsService: PackagingLabelsService) {
    this.labels = this.utilService.deepCopy(this.packagingLabelsService.labels);
  }

  public ngOnInit() {
    this.updateUnitAmountText();
    this.loadUnitListForMode();
    this.missingUnitOrQuantityMessage = this.label + ' Unit and ' + this.label + ' Quantity must be specified.';
    this.quantityNotGreaterThanZeroMessage = this.label + ' Quantity must be greater than 0.';
    this.quantityIsInvalidMessage = this.label + ' quantity must be between ' + this.minimumUnitQuantity.toLocaleString() +
      ' and ' + this.maximumUnitQuantity.toLocaleString() + '.';
  }

  public onUnitChanged(): void {
    if (this.unit) {
      this.updateUnitAmountText();
      this.unitChange.emit(this.unit);
      if (this.unitText !== undefined) {
        this.unitTextChange.emit(this.getUnitText(this.unit));
      }
    }
    this.checkForValidationErrors();
  }

  public onQuantityChanged(): void {
    this.quantityIsInvalid = false;
    if ((this.quantity !== null) && (this.quantity <= 0)) {
      this.quantityNotGreaterThanZero = true;
    } else if ((this.quantity < this.minimumUnitQuantity) || (this.quantity > this.maximumUnitQuantity)) {
      this.quantityIsInvalid = true;
    } else {
      this.quantityNotGreaterThanZero = false;
      this.quantityIsInvalid = false;
      this.updateUnitAmountText();
      this.quantityChange.emit(this.quantity);
    }
    this.checkForValidationErrors();
  }

  public isValid(): boolean {
    const isValid: boolean = ((!this.quantityNotGreaterThanZero) && (!this.missingUnitOrQuantity) && (!this.quantityIsInvalid));
    return isValid;
  }

  public getValidationErrors(): Array<string> {
    const validationErrors: Array<string> = [];
    if (this.missingUnitOrQuantity) {
      validationErrors.push(this.missingUnitOrQuantityMessage);
    }
    if (this.quantityNotGreaterThanZero) {
      validationErrors.push(this.quantityNotGreaterThanZeroMessage);
    }
    if (this.quantityIsInvalid) {
      validationErrors.push(this.quantityIsInvalidMessage);
    }
    return validationErrors;
  }

  public onTogglePanelClick(): void {
    this.showPanel = !this.showPanel;
  }

  private updateUnitAmountText() {
    this.unitAmountText = '';
    if (this.quantityIsInvalid || this.quantityNotGreaterThanZero || this.missingUnitOrQuantity) {
      this.unitAmountText = '';
    } else {
      this.unitAmountText = '';
      const qty: string = this.utilService.isNullOrEmpty(this.quantity) ? '' : this.quantity.toString();
      const unit: string = this.utilService.isNullOrEmpty(this.unit) ? '' : this.getUnitText(this.unit);

      if (this.mode.toUpperCase() === this.PACKAGE_UNIT_MODE) {
        this.unitAmountText += unit;
        if ((!this.utilService.isNullOrEmpty(this.quantity)) && (!this.utilService.isNullOrEmpty(this.unit))) {
          this.unitAmountText += ' of ';
        }
        this.unitAmountText += qty;
      } else {
        this.unitAmountText = qty + ' ' + unit;
      }
      this.unitAmountText.trim();
    }
  }

  private loadUnitListForMode() {
    if (this.utilService.isNullOrEmpty(this.mode)) {
      this.mode = this.PACKAGE_UNIT_MODE;
    }
    switch (this.mode.toUpperCase()) {
      case this.PACKAGE_UNIT_MODE:
        this.unitList = this.packageUnitApiService.packageUnitList;
        break;
      case this.SIZE_MODE:
        this.unitList = this.packageUnitApiService.sizeUnitList;
        break;
      case this.WEIGHT_MODE:
        this.unitList = this.packageUnitApiService.weightUnitList;
        break;
    }
  }

  private getUnitText(ansiPackUnit: string): string {
    switch (this.mode.toUpperCase()) {
      case this.PACKAGE_UNIT_MODE:
        return this.packageUnitApiService.getPackageUnitTextByAnsiPackUnit(ansiPackUnit);
        break;
      case this.SIZE_MODE:
        return this.packageUnitApiService.getSizeUnitTextByAnsiPackUnit(ansiPackUnit);
        break;
      case this.WEIGHT_MODE:
        return this.packageUnitApiService.getWeightUnitTextByAnsiPackUnit(ansiPackUnit);
        break;
    }
  }

  private checkForValidationErrors() {
    this.missingUnitOrQuantity = false;
    this.quantityIsInvalid = false;
    if (this.utilService.isNullOrEmpty(this.unit)) {
      this.missingUnitOrQuantity = true;
    } else if (this.quantity === null) {
      this.missingUnitOrQuantity = true;
    }
    if ((this.quantity < this.minimumUnitQuantity) || (this.quantity > this.maximumUnitQuantity)) {
      this.quantityIsInvalid = true;
    }
  }
}
