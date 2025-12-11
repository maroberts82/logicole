import {WorkflowLevelDefinition} from './workflow-level-definition.model';
import {ReviewResult} from './review-result.model';
import {Metadata} from '../../../../models/metadata.model';

export class WorkflowDefinition {
  public id: any;
  public active: boolean;
  public _metadata: Metadata;
  public effectiveDate: Date;
  public levelDefinitions: Array<WorkflowLevelDefinition>;
  public name: string;
  public reviewResponses: Array<ReviewResult>;
  public service: string;
  public updatedBy: string;
  public version: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.active = obj && obj.active || null;
    this._metadata = obj && obj._metadata || new Metadata();
    this.effectiveDate = obj && obj.effectiveDate || null;
    this.levelDefinitions = obj && obj.id || [];
    this.name = obj && obj.id || '';
    this.reviewResponses = obj && obj.reviewResponses || [];
    this.service = obj && obj.id || '';
    this.updatedBy = obj && obj.updatedBy || '';
    this.version = obj && obj.id || '';
  }
}
