import {FieldValidationStatus} from './field-validation-status.model';

export class ApprovalRequestResult extends FieldValidationStatus {
  public approvalCanBeRequested: boolean;
  public recordRequestingApproval: any;
}
