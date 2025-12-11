import {ItemUpdateResult} from '../models/item-update-result.model';
import {NotificationService} from '@lc-services/*';
import {ConflictDetail} from '../models/conflict-detail.model';
import {Injectable} from '@angular/core';
import {FieldValue} from '../models/field-value.model';
import {ExpandCollapseEditService} from '../../common/components/form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {RecordUpdateManagerService} from '../../services/record-update-manager/record-update-manager.service';
import {FieldUpdate} from '../models/field-update.model';

@Injectable()
export class ItemUpdateService {

  constructor(private notificationService: NotificationService,
              private recordUpdateManagerService: RecordUpdateManagerService,
              private expandCollapseEditService: ExpandCollapseEditService) {
    this.expandCollapseEditService.conflictDetails = [];
  }

  public processItemUpdateResult(result: ItemUpdateResult, labels: any) {
    this.recordUpdateManagerService.processItemUpdate(result.databaseItem);
    this.expandCollapseEditService.conflictDetails = [];
    this.removeFieldsHiddenFromUser(result);
    if (result.updatedSuccessfully) {
      let message: string = 'Record was updated.';
      if (result.updatedFieldCount > 0) {
        message += ' ' + result.updatedFieldCount + ' fields were updated.';
        message += '<ul>';
        result.updatedFields.forEach((updatedField) => {
          message += '<li>' + labels[updatedField.updatedFieldValue.fieldName] + '</li>';
        });
        message += '</ul>';
      }
      this.notificationService.successMsgWithHtml(message);
    } else {
      let message: string = result.errorMessage;
      if (result.updateConflicts.length > 0) {
        message += ' ' + result.updateConflicts.length + ' fields were changed while you were editing.';
        message += '<ul>';
        result.updateConflicts.forEach((conflict) => {
          const conflictDetail: ConflictDetail = new ConflictDetail();
          conflictDetail.fieldName = labels[conflict.updatedFieldValue.fieldName];
          conflictDetail.fieldType = conflict.updatedFieldValue.fieldType;
          conflictDetail.initialValue = this.formatOutput(conflict.initialFieldValue);
          conflictDetail.yourValue = this.formatOutput(conflict.updatedFieldValue);
          conflictDetail.databaseValue = this.formatOutput(conflict.databaseFieldValue);
          this.expandCollapseEditService.conflictDetails.push(conflictDetail);

          message += '<li>' + conflictDetail.fieldName + '</li>';
        });
        message += '</ul>';
      }
      this.notificationService.errorMsgWithHtml(message);
    }
  }

  private formatOutput(fieldValue: FieldValue): string {
    if (fieldValue.fieldType === 'object') {
      const obj: any = JSON.parse(fieldValue.value);
      delete obj.id;
      let result: string = JSON.stringify(obj);
      result = result.replace(new RegExp('"', 'g'), '');
      result = result.replace(new RegExp('name:', 'g'), '');
      result = result.replace(new RegExp('{', 'g'), '');
      result = result.replace(new RegExp('}', 'g'), ', ');
      result = result.trim();
      if (result.endsWith(',')) {
        result = result.substring(0, result.length - 1);
      }
      return result;
    } else if (fieldValue.fieldType === 'boolean') {
        let result: string = fieldValue.value;
        switch (result.toLowerCase()) {
          case 'true':
            result = 'Yes';
            break;
          case 'false':
            result = 'No';
            break;
          default:
            break;
        }
        return result;
    } else {
      return fieldValue.value;
    }
  }

  private removeFieldsHiddenFromUser(result: ItemUpdateResult) {

    let updatedFields: Array<FieldUpdate> = [];
    let count = 0;
    for (let i = 0; i < result.updatedFields.length; i++) {
      if (result.updatedFields[i].updatedFieldValue.fieldName.localeCompare('businessRef') !== 0) {
        updatedFields.push(result.updatedFields[i]);
        count++;
      }
    }
    result.updatedFields = updatedFields;
    result.updatedFieldCount = count;
  }
}
