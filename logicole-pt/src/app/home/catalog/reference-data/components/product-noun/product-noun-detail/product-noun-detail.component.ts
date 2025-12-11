import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {ProductNoun} from '../../../../models/product-noun.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {AbiStagingManagementApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-product-noun-detail',
  templateUrl: './product-noun-detail.component.html'
})
export class ProductNounDetailComponent implements OnInit {

  @ViewChild(NgForm) public productNounForm: NgForm;

  private readonly NEW_PRODUCT_NOUN = 'Add New Product Noun';
  private readonly EXISTING_PRODUCT_NOUN = 'Edit Product Noun';

  @Input() public productNoun: ProductNoun;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<ProductNoun> = new EventEmitter();
  @Output() public deleted: EventEmitter<ProductNoun> = new EventEmitter();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public title: string = this.EXISTING_PRODUCT_NOUN;
  public isNewProductNoun: boolean = true;
  public visibility: boolean;

  constructor(private abiStagingManagementApiService: AbiStagingManagementApiService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.productNoun) {
      this.productNoun = new ProductNoun();
      this.title = this.NEW_PRODUCT_NOUN;
    }
  }

  public setType(isNew: boolean) {
    this.isNewProductNoun = isNew;
    this.title = this.isNewProductNoun ? this.NEW_PRODUCT_NOUN : this.EXISTING_PRODUCT_NOUN;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.productNounForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.productNounForm));
    } else {
      this.saved.emit(this.productNoun);
    }
  }

  public delete() {
    this.deleted.emit(this.productNoun);
  }

  public applyCasingAndSubstitutionRules(text: string){
    this.abiStagingManagementApiService.applyCasingAndSubstitutionRules(text)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
          this.productNoun.productNoun = result;
      });
  }
}
