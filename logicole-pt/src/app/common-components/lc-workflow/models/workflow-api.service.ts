import {Observable} from 'rxjs';
import {WorkflowAction} from '../models/workflow-action.model';
import {WorkflowItem} from '../models/workflow-item';
import {WorkflowStepSummary} from '../models/workflow-step-summary.model';

export interface WorkflowApiService {
  takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem>;
  buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]>;
}
