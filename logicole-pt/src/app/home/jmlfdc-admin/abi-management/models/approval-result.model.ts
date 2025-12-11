import {FieldValidationStatus} from './field-validation-status.model';

export class ApprovalResult extends FieldValidationStatus {
  public isApproved: boolean;
  public approvedRecord: any;
}
