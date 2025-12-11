import {AfterViewInit, Component, forwardRef, Input, OnChanges, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlContainer, ControlValueAccessor, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgForm, ValidationErrors, Validator, ValidatorFn} from '@angular/forms';
import {Item} from '../../../../../models/item.model';
import {UtilService} from '../../../../../../../services/util.service';
import {AbiUtilityApiService} from '../../../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service';
import {PackagingDetailsRowComponent} from '../packaging-details-row/packaging-details-row.component';
import {PackagingLabelsService} from '../../../../../services/packaging-labels/packaging-labels.service';
import {ItemService} from '../../../../../item-management/services/item.service';

@Component({
  selector: 'lc-packaging-details',
  templateUrl: './packaging-details.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class PackagingDetailsComponent implements OnInit, OnChanges {
  @Input() public item: Item;
  @Input() public isReadOnly: boolean;

  public displayMode: string = '';
  public selectedRowIndex: number = -1;
  public labels: any = {};

  public hasQuantityDivisibleError: boolean = false;
  public packagingQuantityErrorMessage: string = '';

  constructor(private utilService: UtilService,
              private itemService: ItemService,
              private abiUtilityApiService: AbiUtilityApiService,
              private packagingLabelsService: PackagingLabelsService) {
  }

  public ngOnInit(): void {
    this.labels = this.utilService.deepCopy(this.packagingLabelsService.labels);
  }

  public ngOnChanges(changes: SimpleChanges): void {
    this.validatePackageQuantities();
  }

  public onSetPackageUnitDescriptions(): void {

  }

  public onAddPackaging(): void {
    // this.item.packaging.push(new Packaging());
    // this.selectedRowIndex = this.item.packaging.length - 1;
    this.displayMode = 'add';
  }
  public onEditPackagingByRowIndex(rowIndex: number): void {
    this.selectedRowIndex = rowIndex;
    this.displayMode = 'edit';
  }

  public onDeletePackagingByRowIndex(rowIndex: number): void {
    this.selectedRowIndex = rowIndex;
    this.displayMode = 'delete';
  }

  public onViewPackagingByRowIndex(rowIndex: number): void {
    this.selectedRowIndex = rowIndex;
    this.displayMode = 'view';
  }

  public onDeleteConfirmClicked(): void {
    const index = this.selectedRowIndex;
    this.item.packaging.splice(index, 1);
    this.resetState();
    this.abiUtilityApiService.sortPackagingModel(this.item.packaging);
  }

  public onDeleteCancelClicked(): void {
    this.resetState();
  }


  public getPackagingJson(): string {
    return JSON.stringify(this.item.packaging, null, 3);
  }

  public onDisplayModeChanged(newDisplayMode: string): void {
    this.validatePackageQuantities();
  }

  public validatePackageQuantities() {
    this.packagingQuantityErrorMessage = this.itemService.validatePackageQuantities(this.item);
    this.hasQuantityDivisibleError = (!this.utilService.isNullOrEmpty(this.packagingQuantityErrorMessage));
  }

  public isPackagingDetailsRowComponentVisible(): boolean {
    return ((this.displayMode === 'add') || (this.displayMode === 'edit'));
  }

  private resetState(): void {
    this.displayMode = '';
    this.selectedRowIndex = -1;
    this.hasQuantityDivisibleError = false;
    this.validatePackageQuantities();
  }
}
