import {Injectable} from '@angular/core';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../pipes/string-array-case-insensitive-sort.pipe';
import {LoggerService} from 'app/services/logger/logger.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../services/util.service';
import {SectionSummary} from '../section/models/section-summary.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';
import {SectionApiService} from './section-api.service';
import {BehaviorSubject, Observable} from 'rxjs';
import {Section} from '../section/models/section.model';
import {SectionAudit} from '../section/models/section-audit.model';
import {SectionData} from '../section/models/section-data.model';
import {SpaceLookupService} from './space-lookup.service';
import {SectionComments} from '../section/models/section-comments.model';
import {Attachment, Note} from '@lc-app-models';
import {SectionPaintInformation} from '../section/models/section-paint-information.model';
import {SectionsLookupService} from './sections-lookup.service';
import {PaintType} from '../reference-data/sections-lookup/models/paint-type.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {FacilityApiService} from './facility-api.service';
import {Requirement} from '../requirements/models/requirement.model';
import {Project} from '../project/models/project.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {RequirementsService} from './requirements.service';
import {ProjectService} from './project.service';
import {ProjectSummary} from '../project/models/project-summary.model';
import {ComponentSubtypeRef} from '../reference-data/sections-lookup/models/component-subtype-ref.model';
import {FacilitySystemRef} from '../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {SectionAddition} from '../section/models/section-addition.model';
import {SectionCondition} from '../section/models/section-condition.model';
import {Schedule} from '../../asset/maintenance-schedule/models/schedule.model';
import {finalize, tap} from 'rxjs/operators';
import {SearchResult} from '../../../models/search-result.model';
import {Facility} from '../models/facility.model';
import {ConditionType} from '../reference-data/sections-lookup/models/condition-type.model';

@Injectable({
  providedIn: 'root'
})
export class SectionService {

  public areSectionSummariesLoading: boolean = false;
  public allSectionSummaries: Array<SectionSummary> = [];
  public displayedSectionSummaries: Array<SectionSummary> = [];
  public selectedSectionSummaries: Array<SectionSummary> = [];

  public selectedSection: Section = new Section();
  public pagedSectionIds: string[] = [];

  public addingNewSectionLikeSelectedSection: boolean = false;

  public editingAudit: boolean = false;
  public editingAssets: boolean = false;
  public editingClassification: boolean = false;
  public editingComments: boolean = false;
  public editingConditionCurrent: boolean = false;
  public editingConditionHistory: boolean = false;
  public editingHeader: boolean = false;
  public editingPaintInformation: boolean = false;
  public editingSectionData: boolean = false;
  public editingSystemInformation: boolean = false;
  public editingAdditional: boolean = false;
  public editingCustomFields: boolean = false;
  public editingAnyComponent: boolean = false;

  public loadingQuantityUnits: boolean = false;
  public quantityUnits: string[] = [];
  public loadingPaintTypes: boolean = false;
  public paintTypes: PaintType[] = [];
  public loadingConditionTypeScale: boolean = false;
  public conditionTypeScale: ConditionType[] = [];
  public dashboardReportSelection: string = '';

  // used by the checkSectionName() method in section-details
  public newSectionSystemRef: FacilitySystemRef = new FacilitySystemRef();
  public newSectionSubsystemRef: FacilitySubsystemRef = new FacilitySubsystemRef();
  public newSectionAssemblyCategoryRef: AssemblyCategoryRef = new AssemblyCategoryRef();
  public newSectionComponentSubtypeRef: ComponentSubtypeRef = new ComponentSubtypeRef();

  // used when creating new Section to alert the section-data component that a new componentSubtype
  // has been selected in the section-system-information component
  public refreshMeasurementUnitRequired$ = new BehaviorSubject<boolean>(false);
  public measurementUnitPerSelectedComponentSubtype: string = '';

  public refreshSectionManagementDataRequired$ = new BehaviorSubject<boolean>(false);
  public refreshWorkOrdersList$ = new BehaviorSubject<boolean>(false);
  public refreshRequirementsList$ = new BehaviorSubject<boolean>(false);
  public refreshProjectsList$ = new BehaviorSubject<boolean>(false);
  public refreshSchedulesList$ = new BehaviorSubject<boolean>(false);
  public refreshAssetListRequired$ = new BehaviorSubject<boolean>(false);

  constructor(private logger: LoggerService,
              private utilService: UtilService,
              private arraySortPipe: ArraySortPipePipe,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              public notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private facilityApiService: FacilityApiService,
              private spaceLookupService: SpaceLookupService,
              private sectionsLookupService: SectionsLookupService,
              private sectionApiService: SectionApiService,
              private requirementService: RequirementsService,
              private projectService: ProjectService) {
    this.logger.debug(`starting SectionService`);
    this.loadQuantityUnits();
    this.loadPaintTypes();
    this.loadConditionTypes();
  }

  public isAnySectionCardBeingEdited() {
    return this.editingHeader ||
      this.isAnySectionCoreCardBeingEdited() ||
      this.isAnySectionAssetsCardBeingEdited() ||
      this.isAnySectionConditionCardBeingEdited();
  }

  public isAnySectionCoreCardBeingEdited() {
    return this.editingAudit ||
      this.editingClassification ||
      this.editingComments ||
      this.editingPaintInformation ||
      this.editingSectionData ||
      this.editingSystemInformation ||
      this.editingAdditional ||
      this.editingCustomFields;
  }

  public isAnySectionAssetsCardBeingEdited() {
    return this.editingAssets;
  }

  public isAnySectionConditionCardBeingEdited() {
    return this.editingConditionCurrent ||
      this.editingConditionHistory;
  }

  public getSectionReport(searchInput: SearchInput): Observable<SectionSummary[]> {
    return this.sectionApiService.getSectionReport(searchInput);
  }

  public getSectionSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]): Observable<SearchResult<SectionSummary>> {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.sectionApiService.getSectionSearchResultsAndAggregations(searchInput);
  }

  private loadQuantityUnits() {
    if (this.quantityUnits.length === 0) {
      this.loadingQuantityUnits = true;
      this.spaceLookupService.getSpaceMeasurementUnits()
        .pipe(finalize(() => this.loadingQuantityUnits = false))
        .subscribe(units => {
          this.quantityUnits = units;
        });
    }
  }

  private loadPaintTypes() {
    if (this.paintTypes.length === 0) {
      this.loadingPaintTypes = true;
      this.sectionsLookupService.getAllPaintTypes()
        .pipe(finalize(() => this.loadingPaintTypes = false))
        .subscribe(paintTypes => {
          this.paintTypes = paintTypes;
        });
    }
  }

  private loadConditionTypes() {
    if (this.conditionTypeScale.length === 0) {
      this.loadingConditionTypeScale = true;
      this.sectionsLookupService.getAllSectionConditionTypes()
        .pipe(finalize(() => this.loadingConditionTypeScale = false))
        .subscribe(conditionTypeScale => {
          this.conditionTypeScale = conditionTypeScale;
        });
    }
  }

  public createSection(section: Section): Observable<Section> {
    // delete PT only fields
    delete section.currentSectionConditionList;
    delete section.historicalSectionConditionList;
    return this.sectionApiService.createSection(section);
  }

  public setSelectedSection(section: Section) {
    section.currentSectionConditionList = [];
    section.historicalSectionConditionList = [];
    for (let i = 0; i < section.sectionConditionList.length; i++) {
      section.sectionConditionList[i].conditionTypeLabel = this.getCondition(section.sectionConditionList[i].currentConditionIndex).displayText;
      if (section.sectionConditionList[i].isCurrent) {
        section.currentSectionConditionList.push(new SectionCondition(section.sectionConditionList[i]));
      } else {
        section.historicalSectionConditionList.push(new SectionCondition(section.sectionConditionList[i]));
      }
    }
    this.selectedSection = this.utilService.deepCopy(section);
  }

  public updateSectionAudit(sectionAudit: SectionAudit): Observable<Section> {
    return this.sectionApiService.updateSectionAudit(sectionAudit);
  }

  public updateSectionComments(sectionComments: SectionComments): Observable<Section> {
    return this.sectionApiService.updateSectionComments(sectionComments);
  }

  public updateSectionData(sectionData: SectionData): Observable<Section> {
    return this.sectionApiService.updateSectionData(sectionData);
  }

  public updateSectionPaintInformation(sectionPaintInformation: SectionPaintInformation): Observable<Section> {
    return this.sectionApiService.updateSectionPaintInformation(sectionPaintInformation);
  }

  public deleteSection(sectionId: string) {
    return this.sectionApiService.deleteSection(sectionId);
  }

  public saveAttachment(attachment: Attachment): Observable<Attachment> {
    return this.sectionApiService.saveAttachment(this.selectedSection.id, attachment);
  }

  public removeAttachment(fileId: string): Observable<boolean> {
    return this.sectionApiService.removeAttachment(this.selectedSection.id, fileId);
  }

  public getMaxUploadSize(): Observable<number> {
    return this.sectionApiService.getMaxUploadSize();
  }

  public saveNote(id: string, noteToSave: Note) {
    return this.sectionApiService.saveNote(id, noteToSave);
  }

  public deleteNote(id: string, noteId: string) {
    return this.sectionApiService.deleteNote(id, noteId);
  }

  public compareObjectsById(o1: any, o2: any) {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return this.sectionApiService.getAssetsByIds(assetList);
  }

  public saveSectionAssets(listToSend: AssetRef[]): Observable<Section> {
    return this.sectionApiService.saveSectionAssets(this.selectedSection.id, listToSend).pipe(
      tap(result => {
        this.setSelectedSection(result);
        this.editingAssets = false;
        this.notificationService.successMsg('Equipment saved successfully');
        this.refreshSchedulesList$.next(true);
      })
    );
  }

  public setSectionActive(id, status: boolean): Observable<Section> {
    return this.sectionApiService.setSectionActive(id, status);
  }

  public determineFacilityYearBuilt(facilityId): Observable<Facility> {
    return this.facilityApiService.getFacilityById(facilityId);
  }

  public getMeasurementUnitPerSelectedComponentSubtype(): string {
    return this.measurementUnitPerSelectedComponentSubtype;
  }

  public setMeasurementUnitPerSelectedComponentSubtype(measurementUnit: string) {
    this.measurementUnitPerSelectedComponentSubtype = measurementUnit;
  }

  public isSectionNameUnique(facilityId: string, sectionId: string, sectionName: string, systemId: string,
                             subsystemId: string, assemblyCategoryId: string, componentSubtypeId: string): Observable<boolean> {
    return this.sectionApiService.isSectionNameUnique(facilityId, sectionId, sectionName, systemId, subsystemId, assemblyCategoryId, componentSubtypeId);
  }

  public getRequirementsBySectionId(sectionId: string): Observable<Requirement[]> {
    return this.sectionApiService.getRequirementsBySectionId(sectionId);
  }

  public getProjectsBySectionId(sectionId: string): Observable<Project[]> {
    return this.sectionApiService.getProjectsBySectionId(sectionId);
  }

  public getWorkOrdersBySectionId(sectionId: string): Observable<WorkOrder[]> {
    return this.sectionApiService.getWorkOrdersBySectionId(sectionId);
  }

  public goToRequirement(id: string) {
    this.requirementService.goToRequirementDetails(id);
  }

  public goToProject(projectSummary: ProjectSummary) {
    this.projectService.goToProject(projectSummary);
  }

  public updateSectionAdditional(sectionAddition: SectionAddition): Observable<Section> {
    return this.sectionApiService.updateSectionAdditional(sectionAddition);
  }

  public updateSectionConditions(sectionId: string, sectionConditions: SectionCondition[]): Observable<Section> {
    return this.sectionApiService.updateSectionConditions(sectionId, sectionConditions);
  }

  public getSchedulesByAssetIds(assetIds: string[]): Observable<Schedule[]> {
    return this.sectionApiService.getSchedulesByAssetIds(assetIds);
  }

  public getRpeAssetsByFacilityAndSystem(sectionId: string,
                                         facilityId: string,
                                         facilitySystemId: string,
                                         facilitySubsystemId: string,
                                         assemblyCategoryId: string): Observable<AssetSummary[]> {
    return this.sectionApiService.getRpeAssetsByFacilityAndSystem(sectionId, facilityId, facilitySystemId, facilitySubsystemId, assemblyCategoryId);
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.sectionApiService.getDocumentTypes();
  }

  public getCondition(conditionIndex: number): ConditionType {
    conditionIndex = conditionIndex || 0;
    let conditionType: ConditionType = new ConditionType();

    const roundedConditionIndex: number = Math.round(conditionIndex);
    for (let i = 0; i < this.conditionTypeScale.length; i++) {
      const condition = this.conditionTypeScale[i];
      if (roundedConditionIndex >= condition.minIndex && roundedConditionIndex <= condition.maxIndex) {
        conditionType = condition;
        break;
      }
    }
    return conditionType;
  }

  public getConditionFloorByType(type: string): number {
    let floor: number = null;
    this.conditionTypeScale
      .filter(condition => condition.type === type)
      .forEach(condition => {
        if (condition.minIndex < (floor === null ? 100 : floor)) {
          floor = condition.minIndex;
      }
    });
    return floor || 0;
  }

  public getConditionCeilingByType(type: string): number {
    let ceiling: number = null;
    this.conditionTypeScale
      .filter(condition => condition.type === type)
      .forEach(condition => {
        if (condition.maxIndex > (ceiling || 0)) {
          ceiling = condition.maxIndex;
        }
    });
    return ceiling || 100;
  }
}
