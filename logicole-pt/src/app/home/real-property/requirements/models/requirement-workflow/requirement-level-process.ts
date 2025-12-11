import {RequirementReview} from './requirement-review';

export class RequirementLevelProcess {
  public stepName: string;
  public reviews: Array<RequirementReview> = [];
}
