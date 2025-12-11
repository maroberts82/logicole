import {LevelRules} from './level-rules.model';
import {Review} from './review.model';
import {OrganizationTypeReference} from '@lc-app-models';

export class WorkflowLevelDefinition {
  public levelId: number;
  public name: string;
  public ownerRoleId: string;
  public nodeTypeRef: OrganizationTypeReference;
  public rules: LevelRules;
  public levelDefinitionReviews: Review;

  constructor(obj?: any) {
    this.levelId = obj && obj.levelId || null;
    this.name = obj && obj.name || '';
    this.ownerRoleId = obj && obj.ownerRoleId || '';
    this.nodeTypeRef = obj && obj.nodeTypeRef || null;
    this.rules = obj && obj.rules || new LevelRules();
    this.levelDefinitionReviews = obj && obj.levelDefinitionReviews || null;
  }
}
