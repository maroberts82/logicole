import {of} from 'rxjs';
import {CapitalImprovementReasonRef} from '../project/models/capital-improvement-reason-ref.model';
import {ProjectCodeRef} from '../project/models/project-code-ref.model';
import {MilestoneRef} from '../project/models/milestone-ref.model';
import {ProjectTypeRef} from '../project/models/project-type-ref.model';

export class ProjectLookupApiServiceMock {
  public addCapitalImprovementReason(capitalImprovementReason: CapitalImprovementReasonRef) {
    return of();
  }

  public updateCapitalImprovementReason(capitalImprovementReason: CapitalImprovementReasonRef) {
    return of();
  }

  public deleteCapitalImprovementReason(capitalImprovementReasonId: string) {
    return  of();
  }

  public getCapitalImprovementReasons() {
    return  of();
  }

  public addProjectCode(projectCode: ProjectCodeRef) {
    return  of();
  }

  public updateProjectCode(projectCode: ProjectCodeRef) {
    return  of();
  }

  public deleteProjectCode(projectCodeId: string) {
    return  of();
  }

  public getProjectCodes() {
    return  of();
  }

  public getRealPropertyTags() {
    return of();
  }

  public addProjectMilestone(projectMilestone: MilestoneRef)   {
    return  of();
  }

  public updateProjectMilestone(projectMilestone: MilestoneRef) {
    return of();
  }

  public deleteProjectMilestone(projectMilestoneId: string) {
    return of();
  }

  public getProjectMilestones() {
    return of();
  }

  public addProjectType(projectType: ProjectTypeRef)  {
    return of();
  }

  public updateProjectType(projectType: ProjectTypeRef) {
    return  of();
  }

  public deleteProjectType(projectTypeId: string) {
    return of();
  }

  public getProjectTypes() {
    return of();
  }

  public getRealPropertyPriorities() {
    return of();
  }

  public getProjectEstimateTypes() {
    return of();
  }

  public getProjectChecklistStatus() {
    return of();
  }

  public getProjectChecklistDescription() {
    return of();
  }


}
