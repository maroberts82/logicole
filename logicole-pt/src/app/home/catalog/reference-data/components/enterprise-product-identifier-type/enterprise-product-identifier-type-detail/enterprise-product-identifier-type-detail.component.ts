import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {EnterpriseProductIdentifierType} from '../../../../models/enterprise-product-identifier-type.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-enterprise-product-identifier-type-detail',
  templateUrl: './enterprise-product-identifier-type-detail.component.html'
})
export class EnterpriseProductIdentifierTypeDetailComponent implements OnInit {

  @ViewChild(NgForm) public enterpriseProductIdentifierTypeForm: NgForm;

  private readonly NEW_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE = 'Add New Enterprise Product Identifier Type';
  private readonly EXISTING_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE = 'Edit Enterprise Product Identifier Type';

  @Input() public enterpriseProductIdentifierType: EnterpriseProductIdentifierType;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<EnterpriseProductIdentifierType> = new EventEmitter();
  @Output() public deleted: EventEmitter<EnterpriseProductIdentifierType> = new EventEmitter();

  public title: string = this.EXISTING_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE;
  public isNewEnterpriseProductIdentifierType: boolean = true;
  public visibility: boolean;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.enterpriseProductIdentifierType) {
      this.enterpriseProductIdentifierType = new EnterpriseProductIdentifierType();
      this.title = this.NEW_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE;
    }
  }

  public setType(isNew: boolean) {
    this.isNewEnterpriseProductIdentifierType = isNew;
    this.title = this.isNewEnterpriseProductIdentifierType ? this.NEW_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE : this.EXISTING_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.enterpriseProductIdentifierTypeForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.enterpriseProductIdentifierTypeForm));
    } else {
      this.saved.emit(this.enterpriseProductIdentifierType);
    }
  }

  public delete() {
    this.deleted.emit(this.enterpriseProductIdentifierType);
  }
}
