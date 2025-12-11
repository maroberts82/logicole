import {SearchInput} from '../../../models/search-input.model';
import {Observable, of} from 'rxjs';
import {SectionAudit} from '../section/models/section-audit.model';
import {Section} from '../section/models/section.model';
import {SectionData} from '../section/models/section-data.model';
import {SectionComments} from '../section/models/section-comments.model';
import {Note} from '@lc-app-models';
import {SectionPaintInformation} from '../section/models/section-paint-information.model';
import {SectionSystemInformationAndClassification} from '../section/models/section-system-information-and-classification.model';
import {AssemblyCategoryRef} from '../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {ComponentSubtypeRef} from '../reference-data/sections-lookup/models/component-subtype-ref.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {SectionHeader} from '../section/models/section-header.model';
import {Floor} from '../space/models/floor.model';
import {ComponentSubtypeHierarchy} from '../reference-data/sections-lookup/models/component-subtype-hierarchy.model';
import {TagRef} from '../../../models/tag-ref.model';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {ComponentSubtype} from '../reference-data/sections-lookup/models/component-subtype.model';
import {Requirement} from '../requirements/models/requirement.model';
import {Project} from '../project/models/project.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {SectionAddition} from '../section/models/section-addition.model';
import {Schedule} from '../../asset/maintenance-schedule/models/schedule.model';
import {FacilitySubsystemRef} from '../../asset/maintenance-procedures/models/facility-subsystem-ref.model';

export class SectionApiServiceMock {

  constructor() {
  }

  public createSection(section: Section): Observable<Section> {
    return of(new Section());
  }

  public getSectionById(id): Observable<Section> {
    return of(new Section());
  }

  public getSectionSearchResultsAndAggregations(searchInput: SearchInput) {
    return of([]);
  }

  public updateSectionHeader(sectionHeader: SectionHeader) {
    return of(new Section());
  }

  public updateSectionAudit(sectionAudit: SectionAudit): Observable<Section> {
    return of(new Section());
  }

  public updateSectionComments(sectionComments: SectionComments): Observable<Section> {
    return of(new Section());
  }

  public updateSectionData(sectionData: SectionData): Observable<Section> {
    return of(new Section());
  }

  public saveNote(id: string, noteToSave: Note) {
    return of(new Section());
  }

  public deleteNote(id: string, noteId: string) {
  }

  public updateSectionPaintInformation(sectionPaintInformation: SectionPaintInformation): Observable<Section> {
    return of(new Section());
  }

  public updateSectionSystemInformation(sectionSystemInformation: SectionSystemInformationAndClassification): Observable<Section> {
    return of(new Section());
  }

  public getAssemblyCategoriesForSection(id: string): Observable<AssemblyCategoryRef[]> {
    return of([new AssemblyCategoryRef]);
  }

  public getComponentSubtypesForSectionAssemblyCategory(id: string, assemblyCategoryRef: AssemblyCategoryRef): Observable<ComponentSubtypeRef[]> {
    return of([new ComponentSubtypeRef]);
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return of([]);
  }

  public getRpeAssetsByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return of([]);
  }

  public saveSectionAssets(sectionId: string, assets: AssetRef[]): Observable<Section> {
    return of(new Section());
  }

  public getFloorsByFacilityId(facilityId: string): Observable<Floor[]> {
    return of([new Floor()]);
  }

  public bulkSetSectionsActive(sectionIds: string[]): Observable<BulkUpdateResults> {
    return of(new BulkUpdateResults());
  }

  public bulkSetSectionsInactive(sectionIds: string[]): Observable<BulkUpdateResults> {
    return of(new BulkUpdateResults());
  }

  public getComponentSubtypeHierarchyByComponentSubtypeId(componentSubtypeId: string): Observable<ComponentSubtypeHierarchy> {
    return of(new ComponentSubtypeHierarchy());
  }

  public getComponentSubtypeById(componentSubtypeId: string): Observable<ComponentSubtype> {
    return of(new ComponentSubtype());
  }

  public getFacilitySubsystemsByFacilitySystemId(facilitySystemId: string): Observable<FacilitySubsystemRef[]> {
    return of([new FacilitySubsystemRef()]);
  }

  public getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId(facilitySystemId: string, facilitySubsystemId: string): Observable<AssemblyCategoryRef[]> {
    return of([new AssemblyCategoryRef()]);
  }

  public getComponentSubtypesBySystemHierarchyIds(facilitySystemId: string, facilitySubsystemId: string, assemblyCategoryId: string): Observable<ComponentSubtypeRef[]> {
    return of([new ComponentSubtypeRef()]);
  }

  public getSectionTags() {
    return of([new TagRef()]);
  }

  public setSectionActive(id: string, status: boolean): Observable<Section> {
    return of(new Section());
  }

  public isSectionNameUnique(facilityId: string, sectionId: string, sectionName: string,
                             systemId: string, subsystemId: string, assemblyCategoryId: string, componentSubtypeId: string): Observable<boolean> {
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

  public updateSectionAdditional(sectionAddition: SectionAddition): Observable<Section> {
    return of(new Section());
  }

  public getSchedulesByAssetIds(assetIds: string[]): Observable<Schedule[]> {
    return of([new Schedule()]);
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }
}
