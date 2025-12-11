import { Injectable } from '@angular/core';
import {ProjectLookupApiService} from './project-lookup-api.service';
import {CapitalImprovementReasonRef} from '../project/models/capital-improvement-reason-ref.model';
import {Observable} from 'rxjs';
import {ProjectCodeRef} from '../project/models/project-code-ref.model';
import {MilestoneRef} from '../project/models/milestone-ref.model';
import {ProjectTypeRef} from '../project/models/project-type-ref.model';
import {TagRef} from '../../../models/tag-ref.model';
import {ProjectType} from '../project/models/project-type.model';

@Injectable({
  providedIn: 'root'
})
export class ProjectLookupService {

  constructor(private projectLookupApiService: ProjectLookupApiService) {
  }

  public addCapitalImprovementReason(capitalImprovementReason: CapitalImprovementReasonRef): Observable<CapitalImprovementReasonRef>   {
    return this.projectLookupApiService.addCapitalImprovementReason(capitalImprovementReason);
  }

  public updateCapitalImprovementReason(capitalImprovementReason: CapitalImprovementReasonRef): Observable<CapitalImprovementReasonRef> {
    return this.projectLookupApiService.updateCapitalImprovementReason(capitalImprovementReason);
  }

  public deleteCapitalImprovementReason(capitalImprovementReasonId: string) {
    return this.projectLookupApiService.deleteCapitalImprovementReason(capitalImprovementReasonId);
  }

  public getCapitalImprovementReasons(): Observable<CapitalImprovementReasonRef[]> {
    return this.projectLookupApiService.getCapitalImprovementReasons();
  }

  public addProjectCode(projectCode: ProjectCodeRef): Observable<ProjectCodeRef>   {
    return this.projectLookupApiService.addProjectCode(projectCode);
  }

  public updateProjectCode(projectCode: ProjectCodeRef): Observable<ProjectCodeRef> {
    return this.projectLookupApiService.updateProjectCode(projectCode);
  }

  public deleteProjectCode(projectCodeId: string) {
    return this.projectLookupApiService.deleteProjectCode(projectCodeId);
  }

  public getProjectCodes(): Observable<ProjectCodeRef[]> {
    return this.projectLookupApiService.getProjectCodes();
  }

  public getRealPropertyTags(): Observable<TagRef[]> {
    return this.projectLookupApiService.getRealPropertyTags();
  }

  public getRealPropertyPriorities(): Observable<string[]> {
    return this.projectLookupApiService.getRealPropertyPriorities();
  }

  public addProjectMilestone(projectMilestone: MilestoneRef): Observable<MilestoneRef>   {
    return this.projectLookupApiService.addProjectMilestone(projectMilestone);
  }

  public updateProjectMilestone(projectMilestone: MilestoneRef): Observable<MilestoneRef> {
    return this.projectLookupApiService.updateProjectMilestone(projectMilestone);
  }

  public deleteProjectMilestone(projectMilestoneId: string) {
    return this.projectLookupApiService.deleteProjectMilestone(projectMilestoneId);
  }

  public getProjectMilestones(): Observable<MilestoneRef[]> {
    return this.projectLookupApiService.getProjectMilestones();
  }

  public addProjectType(projectType: ProjectType): Observable<ProjectType>   {
    return this.projectLookupApiService.addProjectType(projectType);
  }

  public updateProjectType(projectType: ProjectTypeRef): Observable<ProjectTypeRef> {
    return this.projectLookupApiService.updateProjectType(projectType);
  }

  public deleteProjectType(projectTypeId: string) {
    return this.projectLookupApiService.deleteProjectType(projectTypeId);
  }

  public getProjectTypes(): Observable<ProjectType[]> {
    return this.projectLookupApiService.getProjectTypes();
  }

  public getProjectImpactReasons(): Observable<string[]> {
    return this.projectLookupApiService.getProjectImpactReasons();
  }

  public getProjectImpactTypes(): Observable<string[]> {
    return this.projectLookupApiService.getProjectImpactTypes();
  }

  public getProjectEstimateTypes(): Observable<string[]> {
    return this.projectLookupApiService.getProjectEstimateTypes();
  }

  public getProjectChecklistDescription(): Observable<string[]> {
    return this.projectLookupApiService.getProjectChecklistDescription();
  }

  public getProjectChecklistStatus(): Observable<string[]> {
    return this.projectLookupApiService.getProjectChecklistStatus();
  }

  public getProjectContractTypes(): Observable<string[]> {
    return this.projectLookupApiService.getProjectContractTypes();
  }
}
