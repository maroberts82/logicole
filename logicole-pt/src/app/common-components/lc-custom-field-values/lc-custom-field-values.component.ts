import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {NotificationService} from '../../services/core';
import {UtilService} from '../../services/util.service';
import {CustomFieldType} from '../../models/custom-field-type.enum';
import {ContentConstants} from '../../constants';
import {CustomFieldValue} from '../../models/custom-field-value.model';
import {PermissionService} from '../../services/permission.service';

@Component({
  selector: 'lc-custom-field-values',
  templateUrl: './lc-custom-field-values.html'
})
export class LcCustomFieldValuesComponent implements OnInit {

  @Input() public customFieldValues: CustomFieldValue[] = [];
  @Input() public customFieldValuesEdit: CustomFieldValue[] = [];
  @Input() public editCustomFieldValuesElement: string;
  @Input() public editButtonDisabled: boolean;
  @Input() public editButtonHidden: boolean;
  @Input() public editingCustomFieldValues: boolean;
  @Input() public newRecordMode: boolean;
  @Input() public isPrimaryHeader: boolean;

  @Output() public editingCustomFieldValuesChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public saveCustomFieldValuesCallback: EventEmitter<CustomFieldValue[]> = new EventEmitter<CustomFieldValue[]>();
  @Output() public getAllCustomFieldValuesCallback: EventEmitter<CustomFieldValue[]> = new EventEmitter<CustomFieldValue[]>();

  @ViewChild('editCustomFieldValuesForm') public editCustomFieldValuesForm: NgForm;

  public hasEditPermission: boolean = false;
  public collapsed: boolean = false;
  public dateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;
  public datePlaceholder: string = ContentConstants.STANDARD_DATE_PLACEHOLDER;
  public FIELD_TYPE_STRING: CustomFieldType = CustomFieldType.STRING;
  public FIELD_TYPE_DATE: CustomFieldType = CustomFieldType.DATE;
  public FIELD_TYPE_INTEGER: CustomFieldType = CustomFieldType.INTEGER;
  public FIELD_TYPE_CURRENCY: CustomFieldType = CustomFieldType.CURRENCY;

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionService,
              public utilService: UtilService) { }

  public ngOnInit(): void {
    this.hasEditPermission = this.permissionService.checkElements(this.editCustomFieldValuesElement);
    this.getAllCustomFieldValuesCallback.emit();
  }

  public editCustomFieldValues(): void {
    this.editingCustomFieldValuesChange.emit(true);
    this.getAllCustomFieldValuesCallback.emit();
  }

  public cancelCustomFieldsEdit(): void {
    this.editingCustomFieldValuesChange.emit(false);
  }

  public saveCustomFieldValuesClicked(): void {
    if (this.utilService.isArrayNullOrEmpty(this.customFieldValuesEdit)) {
      this.notificationService.errorMsg('No Custom Fields have been added.');
    } else if (this.isValid()) {
      this.stripNullAndEmptyCustomFieldValues();
      this.saveCustomFieldValuesCallback.emit(this.customFieldValuesEdit);
    }
  }

  public isValid(): boolean {
    let valid: boolean = true;

    if (this.editCustomFieldValuesForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editCustomFieldValuesForm));
      valid = false;
    }

    return valid;
  }

  public stripNullAndEmptyCustomFieldValues(): void {
    if (!this.utilService.isArrayNullOrEmpty(this.customFieldValuesEdit)) {
      for (let i = this.customFieldValuesEdit.length - 1; i >= 0; i--) {
        let hasNullOrEmptyValue: boolean = true;
        if (this.customFieldValuesEdit[i].customFieldRef.fieldType === CustomFieldType.STRING
          && !this.utilService.isNullOrEmpty(this.customFieldValuesEdit[i].valString)) {
          hasNullOrEmptyValue = false;
        } else if (this.customFieldValuesEdit[i].customFieldRef.fieldType === CustomFieldType.DATE
          && !this.utilService.isNullOrEmpty(this.customFieldValuesEdit[i].valDate)) {
          hasNullOrEmptyValue = false;
        } else if (this.customFieldValuesEdit[i].customFieldRef.fieldType === CustomFieldType.INTEGER
          && !this.utilService.isNullOrEmpty(this.customFieldValuesEdit[i].valInteger)) {
          hasNullOrEmptyValue = false;
        } else if (this.customFieldValuesEdit[i].customFieldRef.fieldType === CustomFieldType.CURRENCY
          && !this.utilService.isNullOrEmpty(this.customFieldValuesEdit[i].valCurrency)) {
          hasNullOrEmptyValue = false;
        }

        if (hasNullOrEmptyValue) {
          this.customFieldValuesEdit.splice(i, 1);
        }
      }
    }
  }

}
