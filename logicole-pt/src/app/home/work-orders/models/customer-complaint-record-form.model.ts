import {WorkOrderForm} from './work-order-form.model';
import {ReportCleaningRequirement} from './report-cleaning-requirement.model';

export class CustomerComplaintRecordForm extends WorkOrderForm {
  public cleaningRequirements: Array<ReportCleaningRequirement>;
  public roomNumbers: string;
}
