import {UserProfileRef} from '../../../../models/user-profile-ref.model';

export class AssetConditionAssessment {
  public installDate: Date = null;
  public lifeExpectancyInYears: number = 0;
  public isAssessmentRequired: boolean = false;
  public assessingOrganization: string = '';
  public pointOfContact: string = '';
  public condition: string = '';
  public conditionDeterminationDate: Date = null;
  public relatedCause: string = '';
  public lifeUsed: string = null;
  public conditionObservations: string = '';
  public conditionRecommendations: string = '';
  public createdDate: Date = null;
  public createdBy: string = '';

  // PT only
  public createdDateFormatted: string = '';
}
