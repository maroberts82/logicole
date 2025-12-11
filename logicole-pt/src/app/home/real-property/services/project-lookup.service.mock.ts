import {CapitalImprovementReasonRef} from '../project/models/capital-improvement-reason-ref.model';
import {Observable, of} from 'rxjs';
import {ProjectCodeRef} from '../project/models/project-code-ref.model';
import {TagRef} from '../../../models/tag-ref.model';
import {MilestoneRef} from '../project/models/milestone-ref.model';
import {ProjectTypeRef} from '../project/models/project-type-ref.model';

export class ProjectLookupServiceMock {
  constructor() {
  }

  public addCapitalImprovementReason(capitalImprovementReason: CapitalImprovementReasonRef): Observable<CapitalImprovementReasonRef>   {
    return of(new CapitalImprovementReasonRef());
  }

  public updateCapitalImprovementReason(capitalImprovementReason: CapitalImprovementReasonRef): Observable<CapitalImprovementReasonRef> {
    return of(new CapitalImprovementReasonRef());
  }

  public deleteCapitalImprovementReason(capitalImprovementReasonId: string) {

  }

  public getCapitalImprovementReasons(): Observable<CapitalImprovementReasonRef[]> {
    return of([new CapitalImprovementReasonRef()]);
  }

  public addProjectCode(projectCode: ProjectCodeRef): Observable<ProjectCodeRef>   {
    return of(new ProjectCodeRef());
  }

  public updateProjectCode(projectCode: ProjectCodeRef): Observable<ProjectCodeRef> {
    return of(new ProjectCodeRef());
  }

  public deleteProjectCode(projectCodeId: string) {
  }

  public getProjectCodes(): Observable<ProjectCodeRef[]> {
    return of([new ProjectCodeRef()]);
  }

  public getRealPropertyTags(): Observable<TagRef[]> {
    return of([new TagRef()]);
  }

  public addProjectMilestone(projectMilestone: MilestoneRef): Observable<MilestoneRef>   {
    return of(new MilestoneRef());
  }

  public updateProjectMilestone(projectMilestone: MilestoneRef): Observable<MilestoneRef> {
    return of(new MilestoneRef());
  }

  public deleteProjectMilestone(projectMilestoneId: string) {

  }

  public getProjectMilestones(): Observable<MilestoneRef[]> {
    return of([new MilestoneRef()]);
  }

  public addProjectType(projectType: ProjectTypeRef): Observable<ProjectTypeRef>   {
    return of(new ProjectTypeRef());
  }

  public updateProjectType(projectType: ProjectTypeRef): Observable<ProjectTypeRef> {
    return of(new ProjectTypeRef());
  }

  public deleteProjectType(projectTypeId: string) {

  }

  public getProjectTypes(): Observable<ProjectTypeRef[]> {
    return of([new ProjectTypeRef()]);
  }

  public getProjectImpactReasons(): Observable<string[]> {
    return of ([]);
  }

  public getProjectImpactTypes(): Observable<string[]> {
    return of ([]);
  }

  public getProjectEstimateTypes(): Observable<string[]> {
    return of ([]);
  }

  public getProjectChecklistDescription(): Observable<string[]> {
    return of ([]);
  }

  public getProjectChecklistStatus(): Observable<string[]> {
    return of ([]);
  }
}
