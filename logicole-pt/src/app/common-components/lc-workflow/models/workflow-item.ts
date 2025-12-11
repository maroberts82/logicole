import {WorkflowState} from './workflow-state.model';

export interface WorkflowItem {
  getWorkflowState(): WorkflowState;
}
