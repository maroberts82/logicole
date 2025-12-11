import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../services/api.service';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {LoggerService} from '@lc-logger-service';
import {SearchInput} from '../../../models/search-input.model';
import {Observable} from 'rxjs';
import {Section} from '../section/models/section.model';
import {SectionAudit} from '../section/models/section-audit.model';
import {SectionData} from '../section/models/section-data.model';
import {SectionComments} from '../section/models/section-comments.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {Attachment, Note} from '@lc-app-models';
import {Project} from '../project/models/project.model';
import {Requirement} from '../requirements/models/requirement.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {map} from 'rxjs/operators';
import {SectionPaintInformation} from '../section/models/section-paint-information.model';
import {SectionSystemInformationAndClassification} from '../section/models/section-system-information-and-classification.model';
import {AssemblyCategoryRef} from '../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {ComponentSubtypeRef} from '../reference-data/sections-lookup/models/component-subtype-ref.model';
import {SectionHeader} from '../section/models/section-header.model';
import {Floor} from '../space/models/floor.model';
import {ComponentSubtypeHierarchy} from '../reference-data/sections-lookup/models/component-subtype-hierarchy.model';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {SectionDashboardInfo} from '../../dashboard/models/section-dashboard-info';
import {ComponentSubtype} from '../reference-data/sections-lookup/models/component-subtype.model';
import {SectionAddition} from '../section/models/section-addition.model';
import {FacilitySubsystemRef} from '../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {SectionCondition} from '../section/models/section-condition.model';
import {Schedule} from '../../asset/maintenance-schedule/models/schedule.model';
import {CustomFieldValue} from '../../../models/custom-field-value.model';
import {SectionSummary} from '../section/models/section-summary.model';
import {SearchResult} from '../../../models/search-result.model';

@Injectable({
  providedIn: 'root'
})
export class SectionApiService extends ApiService {
  public serviceName: string = 'Section Api Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SECTION_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public createSection(section: Section): Observable<Section> {
    return this.post('createSection', section);
  }

  public getSectionById(id): Observable<Section> {
    return this.get('getSectionById?id=' + id, true);
  }

  public getSectionReport(searchInput: SearchInput): Observable<SectionSummary[]> {
    return this.post('getSectionReport', searchInput);
  }

  public getSectionSearchResultsAndAggregations(searchInput: SearchInput): Observable<SearchResult<SectionSummary>> {
    return this.post('getSectionSearchResults', searchInput);
  }

  public updateSectionHeader(sectionHeader: SectionHeader) {
    return this.post(`updateSectionHeader`, sectionHeader);
  }

  public updateSectionAudit(sectionAudit: SectionAudit): Observable<Section> {
    return this.post('updateSectionAudit', sectionAudit);
  }

  public updateSectionComments(sectionComments: SectionComments): Observable<Section> {
    return this.post('updateSectionComments', sectionComments);
  }

  public updateSectionData(sectionData: SectionData): Observable<Section> {
    return this.post('updateSectionData', sectionData);
  }

  public updateSectionPaintInformation(sectionPaintInformation: SectionPaintInformation): Observable<Section> {
    return this.post('updateSectionPaintInformation', sectionPaintInformation);
  }

  public deleteSection(sectionId: string) {
    return this.get('deleteSection?id=' + sectionId);
  }

  public saveAttachment(sectionId: string, attachment: Attachment): Observable<Attachment> {
    return this.post(`saveSectionAttachment?sectionId=${sectionId}`, attachment);
  }

  public removeAttachment(sectionId: string, fileId: string): Observable<boolean> {
    return this.post(`removeSectionAttachment?sectionId=${sectionId}`, fileId);
  }

  public getMaxUploadSize(): Observable<number> {
    return this.get(`getMaxSectionAttachmentSize`);
  }

  public saveNote(id: string, noteToSave: Note) {
    return this.post(`saveNote?id=${id}`, noteToSave);
  }

  public deleteNote(id: string, noteId: string) {
    return this.get('removeNote?id=' + id + '&noteId=' + noteId);
  }

  public updateSectionSystemInformation(sectionSystemInformation: SectionSystemInformationAndClassification): Observable<Section> {
    return this.post('updateSectionSystemInformationAndClassification', sectionSystemInformation);
  }

  public getAssemblyCategoriesForSection(id: string): Observable<AssemblyCategoryRef[]> {
    return this.get(`getAssemblyCategoriesBySectionId?sectionId=` + id);
  }

  public getFacilitySubsystemsByFacilitySystemId(facilitySystemId: string): Observable<FacilitySubsystemRef[]> {
    return this.get(`getFacilitySubsystemsByFacilitySystemId?facilitySystemId=` + facilitySystemId);
  }

  public getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId(
    facilitySystemId: string,
    facilitySubsystemId: string): Observable<AssemblyCategoryRef[]> {
    return this.get(`getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId?facilitySystemId=` +
      facilitySystemId + '&facilitySubsystemId=' + facilitySubsystemId);
  }

  public getComponentSubtypesBySystemHierarchyIds(
    facilitySystemId: string,
    facilitySubsystemId: string,
    assemblyCategoryId: string): Observable<ComponentSubtypeRef[]> {
    return this.get(`getComponentSubtypesBySystemHierarchyIds?facilitySystemId=` +
      facilitySystemId + '&facilitySubsystemId=' + facilitySubsystemId + '&assemblyCategoryId=' + assemblyCategoryId);
  }

  public getComponentSubtypesForSectionAssemblyCategory(id: string, assemblyCategoryRef: AssemblyCategoryRef): Observable<ComponentSubtypeRef[]> {
    return this.post(`getComponentSubtypesForSectionAssemblyCategory?sectionId=${id}`, assemblyCategoryRef);
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return this.post('getAssetsById', assetList);
  }

  public getRpeAssetsByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return this.get('getRpeAssetsByFacilityId?facilityId=' + facilityId);
  }

  public saveSectionAssets(sectionId: string, assets: AssetRef[]): Observable<Section>{
    return this.post('updateSectionAssets?id=' + sectionId, assets);
  }

  public getFloorsByFacilityId(facilityId: string): Observable<Array<Floor>> {
    return this.get('getFloorsByFacilityId?facilityId=' + facilityId);
  }

  public bulkSetSectionsActive(sectionIds: string[]): Observable<BulkUpdateResults> {
    return this.post('bulkSetSectionsActive', sectionIds);
  }

  public bulkSetSectionsInactive(sectionIds: string[]): Observable<BulkUpdateResults> {
    return this.post('bulkSetSectionsInactive', sectionIds);
  }

  public getComponentSubtypeHierarchyByComponentSubtypeId(componentSubtypeId: string): Observable<ComponentSubtypeHierarchy> {
    return this.get(`getComponentSubtypeHierarchyByComponentSubtypeId?componentSubtypeId=` + componentSubtypeId);
  }

  public getComponentSubtypeById(componentSubtypeId: string): Observable<ComponentSubtype> {
    return this.get(`getComponentSubtypeById?componentSubtypeId=` + componentSubtypeId);
  }

  public getSectionTags() {
    return this.get('getSectionTags');
  }

  public setSectionActive(id: string, status: boolean): Observable<Section> {
    return this.get(`setSectionActive?id=` + id + '&status=' + status);
  }

  public isSectionNameUnique(facilityId: string, sectionId: string, sectionName: string, systemId: string,
                             subsystemId: string, assemblyCategoryId: string, componentSubtypeId: string): Observable<boolean> {
    return this.get('isSectionNameUnique?facilityId=' + facilityId + '&sectionId=' + sectionId
      + '&sectionName=' + sectionName + '&systemId=' + systemId + '&subsystemId=' + subsystemId + '&assemblyCategoryId=' + assemblyCategoryId
      + '&componentSubtypeId=' + componentSubtypeId);
  }

  public getRequirementsBySectionId(sectionId: string): Observable<Requirement[]> {
    return this.get('getRequirementsBySectionId?SectionId=' + sectionId);
  }

  public getProjectsBySectionId(sectionId: string): Observable<Project[]> {
    return this.get('getProjectsBySectionId?SectionId=' + sectionId);
  }

  public getWorkOrdersBySectionId(sectionId: string): Observable<WorkOrder[]> {
    return this.get('getWorkOrdersBySectionId?SectionId=' + sectionId)
      .pipe(map(workOrders => this.mapWorkOrdersToBeWorkItems(workOrders)));
  }

  private mapWorkOrdersToBeWorkItems(workOrders: WorkOrder[]): WorkOrder[] {
    return workOrders.map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder));
  }

  private mapWorkOrderToBeWorkItem(workOrder: WorkOrder): WorkOrder {
    return Object.assign(new WorkOrder(), workOrder);
  }

  public getSectionDashboardStats(): Observable<SectionDashboardInfo> {
    return this.get(`getSectionDashboardStats`);
  }

  public updateSectionAdditional(sectionAddition: SectionAddition): Observable<Section> {
    return this.post(`updateSectionAdditional`, sectionAddition);
  }

  public getAllCustomFieldValues(id: string): Observable<CustomFieldValue[]> {
    return this.get(`getAllCustomFieldValues?id=${id}`);
  }

  public saveCustomFieldValues(id: string, customFieldValues: CustomFieldValue[]): Observable<CustomFieldValue[]> {
    return this.post(`saveCustomFieldValues?id=${id}`, customFieldValues);
  }

  public updateSectionConditions(sectionId: string, sectionConditions: SectionCondition[]): Observable<Section> {
    return this.post('updateSectionConditions?sectionId=' + sectionId, sectionConditions);
  }

  public getSchedulesByAssetIds(assetIds: string[]): Observable<Schedule[]> {
    return this.post('getSchedulesByAssetIds', assetIds);
  }

  public getRpeAssetsByFacilityAndSystem(sectionId: string,
                                         facilityId: string,
                                         facilitySystemId: string,
                                         facilitySubsystemId: string,
                                         assemblyCategoryId: string): Observable<AssetSummary[]> {
    return this.get('getRpeAssetsByFacilityAndSystem?sectionId=' + sectionId +
      '&facilityId=' + facilityId +
      '&facilitySystemId=' + facilitySystemId +
      '&facilitySubsystemId=' + facilitySubsystemId +
      '&assemblyCategoryId=' + assemblyCategoryId);
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.get('getDocumentTypes');
  }
}
