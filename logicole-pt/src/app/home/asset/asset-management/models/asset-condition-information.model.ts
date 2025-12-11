import {AssetConditionAssessment} from './asset-condition-assessment.model';

export class AssetConditionInformation {
  public installDate: Date = null;
  public upgradeDate: Date = null;
  public ageInYears: number = null;
  public lifeRemainingInYears: number = null;
  public lifeExpectancyInYears: number = null;
  public isAssessmentRequired: boolean = true;
  public assessments: Array<AssetConditionAssessment> = [];
}
