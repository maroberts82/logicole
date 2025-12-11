import {SearchCriterion} from '../../../models/search-criterion.model';
import {BehaviorSubject, Observable, of} from 'rxjs';
import {SectionSummary} from '../section/models/section-summary.model';
import {LcDataWrapperComponent} from '@lc-common-components';
import {Section} from '../section/models/section.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {Requirement} from '../requirements/models/requirement.model';
import {Project} from '../project/models/project.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {Schedule} from '../../asset/maintenance-schedule/models/schedule.model';
import {SearchInput} from '../../../models/search-input.model';
import {ConditionType} from '../reference-data/sections-lookup/models/condition-type.model';

export class SectionServiceMock {

  public areSectionSummariesLoading: boolean = false;
  public allSectionSummaries: Array<SectionSummary> = [];
  public selectedSectionSummaries: Array<SectionSummary> = [];
  public sectionsWrapperComponent: LcDataWrapperComponent;

  public selectedSection: Section = new Section();
  public pagedSectionIds: string[] = [];

  public editingHeader: boolean = false;

  public refreshSectionManagementDataRequired$ = new BehaviorSubject<boolean>(false);

  constructor() {
  }

  public getSectionSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]) {
    return of([]);
  }

  public isAnySectionCardBeingEdited() {
  }

  public getMaxUploadSize() {
    return of(100);
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return of([]);
  }

  public getSectionReport(searchInput: SearchInput): Observable<SectionSummary[]>{
    return of([]);
  }

  public getRpeAssetsByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return of([]);
  }

  public isSectionNameUnique(facilityId: string, sectionId: string, sectionName: string, systemId: string,
                             subsystemId: string, assemblyCategoryId: string, componentSubtypeId: string): Observable<boolean> {
    return of(true);
  }

  public getRequirementsBySectionId(sectionId: string): Observable<Requirement[]> {
    return of([new Requirement()]);
  }

  public getProjectsBySectionId(sectionId: string): Observable<Project[]> {
    return of([new Project()]);
  }

  public getWorkOrdersBySectionId(sectionId: string): Observable<WorkOrder[]> {
    return of([new WorkOrder()]);
  }

  public getSchedulesByAssetIds(assetIds: string[]): Observable<Schedule[]> {
    return of([new Schedule()]);
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }

  public getCondition(conditionIndex: number, labelType: string): ConditionType {
    return new ConditionType();
  }
}
