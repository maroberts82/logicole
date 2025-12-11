import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {PackageUnit} from '../../../../../abi-search/models/package-unit.model';

@Component({
  selector: 'lc-packaging-unit-detail',
  templateUrl: './packaging-unit-detail.component.html'
})
export class PackagingUnitDetailComponent implements OnInit {

  @ViewChild(NgForm) public packagingUnitForm: NgForm;

  private readonly NEW_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE = 'Add New Packaging Unit';
  private readonly EXISTING_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE = 'Edit Packaging Unit';

  @Input() public packagingUnit: PackageUnit;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<PackageUnit> = new EventEmitter();
  @Output() public deleted: EventEmitter<PackageUnit> = new EventEmitter();

  public title: string = this.EXISTING_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE;
  public isNewPackagingUnit: boolean = true;
  public visibility: boolean;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.packagingUnit) {
      this.packagingUnit = new PackageUnit();
      this.title = this.NEW_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE;
    }
  }

  public setType(isNew: boolean) {
    this.isNewPackagingUnit = isNew;
    this.title = this.isNewPackagingUnit ? this.NEW_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE : this.EXISTING_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.packagingUnitForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.packagingUnitForm));
    } else {
      this.saved.emit(this.packagingUnit);
    }
  }

  public delete() {
    this.deleted.emit(this.packagingUnit);
  }
}
