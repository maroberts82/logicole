import {OrganizationRef} from '@lc-app-models';
import {RequirementLevelProcess} from './requirement-level-process';

export class RequirementWorkflowProcess {
  public currentOrganizationRef: OrganizationRef;
  // TODO: Add comments here

  // TODO: Add review history here

  // TODO: Level Review Results can be added here
  public levelProcessList: Array<RequirementLevelProcess> = [];
}
