import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {LcSelectInputModel} from '../../../../../../common-components/form-inputs/lc-select-input/lc-select-input.model';
import {BuyerSellerAccountDTO} from '../../../../../order/models/buyer-seller-account-dto.model';
import {UtilService} from '../../../../../../services/util.service';
import {CatalogService} from '../../../services/catalog.service';
import {PackagingDetail} from '../../../../models/packaging-detail.model';
import {CatalogItem} from '../../../../models/catalog-item.model';
import {PackageUnitApiService} from '../../../../services/package-unit-api/package-unit-api.service';
import {PackageUnit} from '../../../../../abi-search/models/package-unit.model';

@Component({
  selector: 'lc-select-supplier-packaging',
  templateUrl: './select-supplier-packaging.component.html'
})
export class SelectSupplierPackagingComponent implements OnInit, OnChanges {
  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public supplierPackaging: PackageUnit;
  @Output() public supplierPackagingChange: EventEmitter<PackageUnit> = new EventEmitter<PackageUnit>();

  public supplierPackagingDropdownList: Array<LcSelectInputModel> = [];
  public selectedAnsiPackUnit: string = null;

  constructor(private catalogService: CatalogService,
              private utilService: UtilService,
              private packageUnitApiService: PackageUnitApiService) {
  }

  public ngOnInit(): void {
    this.buildSupplierPackagingList();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['supplierPackaging']) {
      const change = changes['supplierPackaging'];
      if (change && !this.utilService.isNullOrUndefined(this.supplierPackaging)) {
        this.buildSupplierPackagingList();
        this.selectedAnsiPackUnit = this.supplierPackaging.ansiPackUnit;
      }
    }
  }

  public onPackagingChanged(): void {
    const selectedPackagingUnit: PackageUnit = this.packageUnitApiService.getPackageUnitByAnsiPackUnit(this.selectedAnsiPackUnit);
    this.supplierPackagingChange.emit(selectedPackagingUnit);
  }

  private buildSupplierPackagingList(): void {
    this.supplierPackagingDropdownList = this.packageUnitApiService.packageUnitList;
  }
}
