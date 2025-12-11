import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {ProductType} from '../../../../models/product-type.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {AbiStagingManagementApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-product-type-detail',
  templateUrl: './product-type-detail.component.html'
})
export class ProductTypeDetailComponent implements OnInit {

  @ViewChild(NgForm) public productTypeForm: NgForm;

  private readonly NEW_PRODUCT_TYPE = 'Add New Product Type';
  private readonly EXISTING_PRODUCT_TYPE = 'Edit Product Type';

  @Input() public productType: ProductType;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<ProductType> = new EventEmitter();
  @Output() public deleted: EventEmitter<ProductType> = new EventEmitter();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public title: string = this.EXISTING_PRODUCT_TYPE;
  public isNewProductType: boolean = true;
  public visibility: boolean;

  constructor(private abiStagingManagementApiService: AbiStagingManagementApiService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.productType) {
      this.productType = new ProductType();
      this.title = this.NEW_PRODUCT_TYPE;
    }
  }

  public setType(isNew: boolean) {
    this.isNewProductType = isNew;
    this.title = this.isNewProductType ? this.NEW_PRODUCT_TYPE : this.EXISTING_PRODUCT_TYPE;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.productTypeForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.productTypeForm));
    } else {
      this.saved.emit(this.productType);
    }
  }

  public delete() {
    this.deleted.emit(this.productType);
  }

  public applyCasingAndSubstitutionRules(text: string){
    this.abiStagingManagementApiService.applyCasingAndSubstitutionRules(text)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
          this.productType.productType = result;
      });
  }
}
