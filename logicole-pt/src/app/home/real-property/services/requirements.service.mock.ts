import {Observable, of, Subject} from 'rxjs';
import {RequirementSummary} from '../requirements/models/requirement-summary.model';
import {Requirement} from '../requirements/models/requirement.model';
import {Attachment, Note} from '@lc-app-models';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {FacilityRef} from '../models/facility-ref.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {RequirementPrioritization} from '../requirements/models/requirement-prioritization.model';
import {DaForm4283Form} from '../requirements/models/da-form-4283-form.model';
import {DdForm1391Form} from '../requirements/models/dd-form-1391-form.model';

export class RequirementServiceMock {

  public selectedRequirement: Requirement;
  public requirementSelections: RequirementSummary[] = [];

  public editingAnyComponent: boolean = false;
  public editingAnalysisTitle: string = '';

  public editingDescriptionChanged$: Subject<boolean> = new Subject<boolean>();
  public editingJustificationChanged$: Subject<boolean> = new Subject<boolean>();
  public selectedRequirementChanged$: Subject<Requirement> = new Subject<Requirement>();
  public selectedRequirementUpdated$: Subject<Requirement> = new Subject<Requirement>();
  public currentRequirementChanged$: Subject<Requirement> = new Subject<Requirement>();

  constructor() {
    this.selectedRequirement = new Requirement({
      id: '123',
      facilityRef: {id: '456'},
      siteRef: {id: '123'}
    } as Requirement);
  }

  public compareObjectsById(o1: any, o2: any): boolean {
    return true;
  }

  public setEditing(component: string, value: boolean) {
  }

  public getRequirementsSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]): Observable<RequirementSummary[]> {
    return of([]);
  }

  public getRequirementById(requirementId: string): Observable<Requirement> {
    return of(new Requirement());
  }

  public getRequirementSummariesByRoomId(roomId: string): Observable<RequirementSummary[]> {
    return of([]);
  }

  public generateDaForm4283Form(requirementIds: string[]): Observable<DaForm4283Form[]> {
    return of([]);
  }

  public generateDdForm1391Form(requirementIds: string[]): Observable<DdForm1391Form[]> {
    return of([]);
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return of([]);
  }

  public getRpeAssetsByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return of([]);
  }

  public getMaxRequirementAttachmentSize(): Observable<number> {
    return of(0);
  }

  public isAnalysisEditing() {
    return true;
  }

  public isRequirementDescriptionBoxOpen(): Observable<boolean> {
    return of(true);
  }

  public isRequirementJustificationBoxOpen(): Observable<boolean> {
    return of(true);
  }

  public isRequirementAnalysisBoxOpen(): Observable<boolean> {
    return of(true);
  }

  public refreshNotes() {
  }

  public removeNote(note: Note) {
  }

  public saveEstimateDetails(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveEstimateList(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveEstimateOverhead(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveEstimateValidation(): Observable<Requirement> {
    return of(new Requirement());
  }

  public removeRequirementAttachment(fileId: string): Observable<boolean> {
    return of(true);
  }

  public saveCurrentSituation(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveEconomicAnalysis(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveHazmatInfo(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveImpactNotProvided(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveOtherProposedProjects(): Observable<Requirement> {
    return of(new Requirement());
  }

  public savePhasingSummary(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveProjectExplanation(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementExplanation(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementArea(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementAttachment(attachment: Attachment): Observable<Attachment> {
    return of(new Attachment());
  }

  public saveRequirementAudit(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementAdditional(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementClassification(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementHeader(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementDescription(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementJustification(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementProgram(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementRequest(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementAssets(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementSections(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementRooms(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementZones(): Observable<Requirement> {
    return of(new Requirement());
  }

  public saveRequirementPackage(): Observable<Requirement> {
    return of(new Requirement());
  }

  public getProgramFiscalYears(): Observable<string[]> {
    return of([]);
  }

  public getUnfundedRequirements(fiscalYear: string): Observable<RequirementPrioritization[]> {
    return of ([]);
  }

  public saveRequirementPrioritization(fiscalYear: string, requirementPrioritization: RequirementPrioritization[]): Observable<RequirementPrioritization[]> {
    return of([]);
  }

  public setRequirementDescriptionBoxOpen(isOpen: boolean): void {
  }

  public setRequirementJustificationBoxOpen(isOpen: boolean): void {
  }

  public setRequirementAnalysisBoxOpen(isOpen: boolean): void {
  }

  public saveRequirementNote(note: Note) {
  }

  public isConfirmDeletePackageBoxOpen(): Observable<boolean> {
    return of(true);
  }

  public createRequirementFromAsset(assetId: string): Observable<Requirement> {
    return of(new Requirement());
  }

  public isConfirmCreateProjectBoxOpen(): Observable<boolean> {
    return of(true);
  }

  public setConfirmCreateProjectBoxOpen(isOpen: boolean, buttonType?: string): void {
  }

  public createProjectFromRequirement(): void {
  }

  public isConfirmCreateWorkOrderBoxOpen(): Observable<boolean> {
    return of(true);
  }

  public setConfirmCreateWorkOrderBoxOpen(isOpen: boolean, buttonType?: string) {
  }

  public createWorkOrderFromRequirement(): void {
  }

  public isFciIndicatorBoxOpen(): Observable<boolean> {
    return of(true);
  }

  public isOverlayWorkEstimateBoxOpen(): Observable<boolean> {
    return of(true);
  }

  public getRpeAssetsByRequirementId(requirementId: string): Observable<AssetSummary[]> {
    return of([]);
  }

  public get facilityRefs(): FacilityRef[] {
    return [];
  }

  public setRequirementActive(isActive: boolean): Observable<Requirement> {
    return of(new Requirement());
  }

  public requirementHasAssociatedWorkOrder(): boolean {
    return true;
  }

  public isInClosedWorkflowStep(): boolean {
    return true;
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }
}
