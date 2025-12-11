import {CatalogUpdateResult} from '../models/catalog-update-result.model';
import {NotificationService} from '@lc-services/*';
import {Injectable} from '@angular/core';
import {ConflictDetail} from '../../item-management/models/conflict-detail.model';
import {FieldValue} from '../../item-management/models/field-value.model';
import {ExpandCollapseEditService} from '../../common/components/form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';

@Injectable()
export class CatalogUpdateService {

  constructor(private notificationService: NotificationService,
              private expandCollapseEditService: ExpandCollapseEditService) {
    this.expandCollapseEditService.conflictDetails = [];
  }

  public processCatalogUpdateResult(result: CatalogUpdateResult, labels: any, showNotification: boolean) {
    this.expandCollapseEditService.conflictDetails = [];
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
      if ((showNotification === null) || (showNotification === true)) {
        this.notificationService.successMsgWithHtml(message);
      }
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
}
