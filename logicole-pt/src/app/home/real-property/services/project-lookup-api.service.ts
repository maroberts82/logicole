import { Injectable } from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {CapitalImprovementReasonRef} from '../project/models/capital-improvement-reason-ref.model';
import {ProjectCodeRef} from '../project/models/project-code-ref.model';
import {MilestoneRef} from '../project/models/milestone-ref.model';
import {ProjectTypeRef} from '../project/models/project-type-ref.model';
import {TagRef} from '../../../models/tag-ref.model';
import {ProjectType} from '../project/models/project-type.model';

@Injectable({
  providedIn: 'root'
})
export class ProjectLookupApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.PROJECT_LOOKUP, logger, http, authenticationService, loaderService);
  }


  public addCapitalImprovementReason(capitalImprovementReason: CapitalImprovementReasonRef): Observable<CapitalImprovementReasonRef>   {
    return this.post('createCapitalImprovementReason', capitalImprovementReason);
  }

  public updateCapitalImprovementReason(capitalImprovementReason: CapitalImprovementReasonRef): Observable<CapitalImprovementReasonRef> {
    return this.post('updateCapitalImprovementReason', capitalImprovementReason);
  }

  public deleteCapitalImprovementReason(capitalImprovementReasonId: string) {
    return this.get(`deleteCapitalImprovementReason?capitalImprovementReasonId=${capitalImprovementReasonId}`);
  }

  public getCapitalImprovementReasons(): Observable<CapitalImprovementReasonRef[]> {
    return this.get('getCapitalImproveReason');
  }

  public getRealPropertyTags(): Observable<TagRef[]> {
    return this.get('getRealPropertyTags');
  }

  public getRealPropertyPriorities(): Observable<string[]> {
    return this.get('getProjectPriorities');
  }

  public addProjectCode(projectCode: ProjectCodeRef): Observable<ProjectCodeRef>   {
    return this.post('createProjectCode', projectCode);
  }

  public updateProjectCode(projectCode: ProjectCodeRef): Observable<ProjectCodeRef> {
    return this.post('updateProjectCode', projectCode);
  }

  public deleteProjectCode(projectCodeId: string) {
    return this.get(`deleteProjectCode?projectCodeId=${projectCodeId}`);
  }

  public getProjectCodes(): Observable<ProjectCodeRef[]> {
    return this.get('getProjectCode');
  }

  public addProjectMilestone(projectMilestone: MilestoneRef): Observable<MilestoneRef>   {
    return this.post('createProjectMilestone', projectMilestone);
  }

  public updateProjectMilestone(projectMilestone: MilestoneRef): Observable<MilestoneRef> {
    return this.post('updateProjectMilestone', projectMilestone);
  }

  public deleteProjectMilestone(projectMilestoneId: string) {
    return this.get(`deleteProjectMilestone?milestoneId=${projectMilestoneId}`);
  }

  public getProjectMilestones(): Observable<MilestoneRef[]> {
    return this.get('getProjectMilestone');
  }

  public addProjectType(projectType: ProjectType): Observable<ProjectType>   {
    return this.post('createProjectType', projectType);
  }

  public updateProjectType(projectType: ProjectTypeRef): Observable<ProjectTypeRef> {
    return this.post('updateProjectType', projectType);
  }

  public deleteProjectType(projectTypeId: string) {
    return this.get(`deleteProjectType?projectTypeId=${projectTypeId}`);
  }

  public getProjectTypes(): Observable<ProjectType[]> {
    return this.get('getProjectTypes');
  }

  public getProjectAssignmentReasons(): Observable<string[]> {
    return this.get('getProjectAssignmentReasons');
  }

  public getProjectImpactReasons(): Observable<string[]> {
    return this.get('getProjectImpactReasons');
  }

  public getProjectImpactTypes(): Observable<string[]> {
    return this.get('getProjectImpactTypes');
  }

  public getProjectEstimateTypes(): Observable<string[]> {
    return this.get('getProjectEstimateTypes');
  }

  public getProjectChecklistDescription(): Observable<string[]> {
    return this.get('getProjectChecklistDescription');
  }

  public getProjectChecklistStatus(): Observable<string[]> {
    return this.get('getProjectChecklistStatus');
  }

  public getProjectContractTypes(): Observable<string[]> {
    return this.get('getProjectContractTypes');
  }
}
