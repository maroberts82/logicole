import {ReportAssignment} from './report-assignment.model';
import {ReportAction} from './report-action.model';
import {ReportPart} from './report-part.model';

export class WorkOrderForm {
  public formTitle: string;
  public workOrderNumber: string;
  public subject: string;
  public description: string;
  public requestDate: string;
  public requestTime: string;
  public classification: string;
  public priorityGroup: string;
  public status: string;
  public requesterName: string;
  public requesterPhone: string;
  public organization: string;
  public installation: string;
  public site: string;
  public facility: string;
  public otherLocation: string;
  public estimatedStartDate: string;
  public estimatedCompletionDate: string;
  public assignments: Array<ReportAssignment>;
  public actions: Array<ReportAction>;
  public parts: Array<ReportPart>;
  public descriptionAndJustification: string;
  public remarks: string;
}
