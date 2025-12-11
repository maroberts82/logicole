import {Component, Input, OnInit} from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {CustomFieldRef} from '../../../../../../../models/custom-field-ref.model';
import {CustomFieldValue} from '../../../../../../../models/custom-field-value.model';

@Component({
  selector: 'equipment-record-bulk-update-custom-field',
  templateUrl: './custom-field.component.html',
  styles: []
})
export class CustomFieldComponent implements OnInit {
  @Input() public customFieldRef: CustomFieldRef = new CustomFieldRef();

  public customFieldValue: CustomFieldValue;
  private initialCustomFieldValue: CustomFieldValue;

  public isCustomFieldSelected: boolean = false;

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.initialCustomFieldValue = new CustomFieldValue({customFieldRef: this.customFieldRef});
    this.customFieldValue = new CustomFieldValue({customFieldRef: this.customFieldRef});
  }

  public onChangeCustomFieldSelected(customFieldRefId: string): void {
    this.customFieldValue = new CustomFieldValue({customFieldRef: this.customFieldRef});
    if (this.isCustomFieldSelected) {
      this.assetManagementBulkUpdateService.customFieldsUpdatedValueMap.set(customFieldRefId, this.initialCustomFieldValue);
    } else {
      this.assetManagementBulkUpdateService.customFieldsUpdatedValueMap.delete(customFieldRefId);
    }
    this.assetManagementBulkUpdateService.customFieldsUpdatedValue =
      this.setCustomFieldsUpdatedValue(this.assetManagementBulkUpdateService.customFieldsUpdatedValueMap);
    this.assetManagementBulkUpdateService.refreshTypeSelections();
  }

  public onChangeCustomFieldValue(customFieldRefId: string): void {
    this.assetManagementBulkUpdateService.customFieldsUpdatedValueMap.set(customFieldRefId, this.customFieldValue);
    this.assetManagementBulkUpdateService.customFieldsUpdatedValue =
      this.setCustomFieldsUpdatedValue(this.assetManagementBulkUpdateService.customFieldsUpdatedValueMap);
  }

  private setCustomFieldsUpdatedValue(customFieldsMap: Map<string, CustomFieldValue>): Array<CustomFieldValue> {
    return Array.from(customFieldsMap.values()).sort((a, b) => {
      const aLabel = a.customFieldRef && a.customFieldRef.label || '';
      const bLabel = a.customFieldRef && a.customFieldRef.label || '';
      if (aLabel < bLabel) {
        return -1;
      }
      if (aLabel > bLabel) {
        return 1;
      }
      return 0;
    });
  }

}
