import {WorkflowComment} from './workflow-comment.model';
import {WorkflowProcessHistory} from './workflow-process-history.model';
import {WorkflowLevelProcessing} from './workflow-level-processing.model';
import {WorkflowDefinitionRef} from './workflow-definition-ref.model';

export class WorkflowProcessing {
  public id: any;
  public comments: Array<WorkflowComment>;
  public currentLevelId: number;
  public currentLevel: WorkflowLevelProcessing;
  public currentStatus: string;
  public currentOwnerRole: string;
  public isCompleted: boolean;
  public history: Array<WorkflowProcessHistory>;
  public requestId: string;
  public workflowDefinitionRef: WorkflowDefinitionRef;
  public levels: Array<WorkflowLevelProcessing>;
  public dmlssStatus: string;
  public dmlssStatusMsg: string;
  public dmlssReceivedDate: Date;
  public updatedBy: String;
  public updatedDate: Date;

  constructor(obj?: Partial<WorkflowProcessing>) {
    this.id = obj && obj.id || '';
    this.isCompleted = obj && obj.isCompleted || false;
    this.comments = obj && obj.comments || [];
    this.currentLevelId = obj && obj.currentLevelId || null;
    this.currentLevel = obj?.currentLevel ?? new WorkflowLevelProcessing();
    this.currentStatus = obj && obj.currentStatus || '';
    this.currentOwnerRole = obj && obj.currentOwnerRole || '';
    this.history = obj && obj.history || [];
    this.requestId = obj && obj.requestId || '';
    this.workflowDefinitionRef = obj && obj.workflowDefinitionRef || null;
    this.levels = obj && obj.levels || [];
    this.dmlssStatus = obj && obj.dmlssStatus || '';
    this.dmlssStatusMsg = obj && obj.dmlssStatusMsg || '';
    this.dmlssReceivedDate = obj && obj.dmlssReceivedDate || null;
    this.updatedBy = obj && obj.updatedBy || '';
    this.updatedDate = obj && obj.updatedDate || null;
  }
}
