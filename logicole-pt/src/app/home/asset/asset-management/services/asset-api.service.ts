import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {Asset} from '../models/asset.model';
import {Observable} from 'rxjs';
import {AssetAcquisitionInformation} from '../models/asset-acquisition-information.model';
import {AssetConditionInformation} from '../models/asset-condition-information.model';
import {Features} from '../models/features.model';
import {AssetLocationInformation} from '../models/asset-location-information.model';
import {AssemblyInformation} from '../models/assembly-information.model';
import {AuditInformation} from '../models/audit-information.model';
import {PartsInformation} from '../models/parts-information.model';
import {PipelineInformation} from '../models/pipeline-information.model';
import {EquipmentInformation} from '../models/equipment-information.model';
import {Attachment, Note} from '@lc-app-models';
import {RiskLevel} from '../../classification-request/models/risk-level.model';
import {SearchInput} from '../../../../models/search-input.model';
import {ConditionEntry} from '../models/conditionEntry.model';
import {ProductInformation} from '../models/product-information.model';
import {Facility} from '../../../real-property/models/facility.model';
import {CapacityUnit} from '../models/capacity-unit.model';
import {SpecificationUnit} from '../models/specification-unit.model';
import {AssetInventoryStats} from '../../../dashboard/models/asset-inventory-stats';
import {AssetWarrantyInfo} from '../../asset-warranty-info/models/asset-warranty-info';
import {Room} from '../../../real-property/space/models/space.model';
import {Zone} from '../../../real-property/space/models/zone.model';
import {WorkOrderHistory} from '../../../work-orders/models/work-order-history.model';
import {Requirement} from '../../../real-property/requirements/models/requirement.model';
import {WorkOrder} from '../../../work-orders/models/work-order.model';
import {AssetManagementBulkUpdateResult} from '../models/asset-management-bulk-update-result.model';
import {AssetManagementBulkUpdateRequest} from '../models/asset-management-bulk-update-request.model';
import {Installation} from '../../../real-property/models/installation.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {AssetBusinessContact} from '../models/asset-business-contact.model';
import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {RegulatoryComplianceSubject} from '../../maintenance-procedures/models/regulatory-compliance-subject.model';
import {Standards} from '../../../work-orders/models/standards.model';
import {RegulatoryComplianceCodeRef} from '../../maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {MaintenanceContractInformation} from '../models/maintenance-contract-information.model';
import {PrimeComponent} from '../models/prime-component.model';
import {SectionSummary} from '../../../real-property/section/models/section-summary.model';
import {CustomFieldValue} from '../../../../models/custom-field-value.model';
import {TagRef} from '../../../../models/tag-ref.model';
import {RealPropertyAsset} from '../models/real-property-asset.model';
import {BusinessContact} from '../../../utilities/business-contacts/models/business-contact.model';
import {AssetCostSummary} from '../models/asset-cost-summary.model';
import {DeletedEquipment} from '../models/deletedEquipment.model';
import {ReferenceDocument} from '../models/reference-document.model';
import {CustomFieldRef} from '../../../../models/custom-field-ref.model';
import {SpaceRef} from '../../../real-property/space/models/space-ref.model';
import {ZoneRef} from '../../../real-property/space/models/zone-ref.model';
import {AdditionalInformation} from '../models/additional-information.model';
import {RoomSummary} from '../../../real-property/space/models/room-summary.model';
import {Section} from '../../../real-property/section/models/section.model';
import {SectionRef} from '../../../real-property/section/models/section-ref.model';
import {Project} from '../../../real-property/project/models/project.model';
import {ProjectSummary} from '../../../real-property/project/models/project-summary.model';
import {Floor} from '../../../real-property/space/models/floor.model';

@Injectable()
export class AssetApiService extends ApiService {

  private serviceName: String = 'Asset Record API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSET_RECORD_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public addAssetNote(assetId: string, note: Note): Observable<Asset> {
    return this.post(`addAssetNote?id=${assetId}`, note);
  }

  public addPartsNote(id: string, noteId: Note): Observable<Asset> {
    return this.post(`addPartsNote?id=${id}`, noteId);
  }

  public addReferenceDocument(assetId: string, referenceDocument: ReferenceDocument): Observable<Asset> {
    return this.post(`addReferenceDocument?id=${assetId}`, referenceDocument);
  }

  public addStandard(assetId: string, standards: Standards): Observable<Asset> {
    return this.post(`addStandard?id=${assetId}`, standards);
  }

  public addSubComponents(assetId: string, subComponentIdList: string[]): Observable<Asset> {
    return this.post(`addSubComponents?id=${assetId}`, subComponentIdList);
  }

  public createDeficiencyWorkOrder(assetId: string): Observable<WorkOrder> {
    return this.post(`createDeficiencyWorkOrder?assetId=${assetId}`, null);
  }

  public createRequirementFromAsset(assetId: string): Observable<Requirement> {
    return this.get('createRequirementFromAsset?assetId=' + assetId);
  }

  public deletePartsNote(id: string, noteId: string): Observable<Asset> {
    return this.post(`deletePartsNote?id=${id}`, noteId);
  }

  public getActiveRequirementCountByAsset(assetId: string): Observable<number> {
    return this.get(`getActiveRequirementCountByAsset?assetId=${assetId}`);
  }

  public getActiveScheduleCountByAssetId(assetId: string): Observable<number> {
    return this.get(`getActiveScheduleCountByAssetId?assetId=${assetId}`);
  }

  public getAllActiveInstallations(): Observable<Array<Installation>> {
    return this.get(`getAllActiveInstallations`);
  }

  public getAssetAge(id: string): Observable<number> {
    return this.get('getAssetAge?id=' + id);
  }

  public getAssetCustomFieldRefs(): Observable<Array<CustomFieldRef>> {
    return this.get('getAssetCustomFieldRefs');
  }

  public getAssetById(id: string): Observable<Asset> {
    return this.get('getAssetById?id=' + id);
  }

  public getAssetContactByBusinessContactId(businessContactId: string): Observable<AssetBusinessContact> {
    return this.get(`getAssetContactByBusinessContactId?businessContactId=${businessContactId}`);
  }

  public getAssetContactByContactId(contactId: string): Observable<AssetBusinessContact> {
    return this.get(`getAssetContactByContactId?contactId=${contactId}`);
  }

  public getAssetInventoryStats(): Observable<AssetInventoryStats> {
    return this.get(`getAssetInventoryStats`);
  }

  public getAssetLifeRemaining(id: string): Observable<number> {
    return this.get('getAssetLifeRemaining?id=' + id);
  }

  public getAssetsByAssetGroupId(assetGroupId: string): Observable<Array<Asset>> {
    return this.get(`getAssetsByAssetGroupId?assetGroupId=${assetGroupId}`);
  }

  public getRpeAssetsWithNoAssetGroup(nomenclatureId: string, facilityId: string): Observable<Array<Asset>> {
    return this.get('getRpeAssetsWithNoAssetGroup?nomenclatureId=' + nomenclatureId + '&facilityId=' + facilityId);
  }

  public getAssetsByWarrantyInfo(assetWarrantyType: string, daysRemainingCheck: number): Observable<Array<AssetWarrantyInfo>> {
    return this.get('getAssetsByWarrantyInfo?assetWarrantyType=' + assetWarrantyType + '&daysRemainingCheck=' + daysRemainingCheck);
  }

  public getAssetsByAssetIds(ids: Array<string>): Observable<Array<Asset>> {
    return this.post('getAssetsByAssetIds', ids);
  }

  public getAssetRecordById(id: string): Observable<Asset> {
    return this.get(`getAssetById?id=${id}`);
  }

  public getAssetSearchResults(searchInput: SearchInput) {
    return this.post('getAssetSearchResults', searchInput);
  }

  public getAssetTags(): Observable<Array<TagRef>> {
    return this.get(`getAssetTags`);
  }

  public getAssetTypes(): Observable<Array<string>> {
    return this.get(`getAssetTypes`);
  }

  public getBusinessContactRefs(isActive: boolean): Observable<BusinessContactRef[]> {
    return this.get(`getBusinessContactRefs?isActive=${isActive}`);
  }

  public getBusinessContacts(isActive: boolean): Observable<BusinessContact[]> {
    return this.get(`getBusinessContacts?isActive=${isActive}`);
  }

  public getCapacityUnits(): Observable<Array<CapacityUnit>> {
    return this.get(`getCapacityUnits`);
  }

  public getConditionCodes(): Observable<Array<ConditionEntry>> {
    return this.get(`getConditions`);
  }

  public getFacilitiesForNodeIdentifier(): Observable<Array<Facility>> {
    return this.get(`getFacilitiesForNodeIdentifier`);
  }

  public getActiveFacilitiesBySiteUid(siteUid: string): Observable<Array<FacilitySummary>> {
    return this.get(`getActiveFacilitiesBySiteUid?rpsuid=` + siteUid);
  }

  public getHazards(): Observable<Array<string>> {
    return this.get(`getEnvironmentalHazards`);
  }

  public getAllCustomFieldValues(id: string): Observable<CustomFieldValue[]> {
    return this.get(`getAllCustomFieldValues?id=${id}`);
  }

  public getMEManufacturerNames(): Observable<Array<string>> {
    return this.get(`getMEManufacturerNames`);
  }

  public getRPEManufacturerNames(): Observable<Array<BusinessContactRef>> {
    return this.get(`getRPEManufacturerNames`);
  }

  public getMaxAttachmentSize() {
    return this.get('getMaxAttachmentSize');
  }

  public getMaxUploadSize() {
    return this.get('getMaxUploadSize');
  }

  public getPrimeComponents(assetId: string, facilityId: string): Observable<Array<PrimeComponent>> {
    return this.get(`getPrimeComponents?assetId=` + assetId + '&facilityId=' + facilityId);
  }

  public getQaQcInspectionMethods(): Observable<Array<string>> {
    return this.get(`getQaQcInspectionMethods`);
  }

  public getRelatedCauses(): Observable<Array<string>> {
    return this.get('getRelatedCauses');
  }

  public getRiskFactors(): Observable<Array<string>> {
    return this.get(`getRiskFactors`);
  }

  public getRiskLevels(): Observable<Array<RiskLevel>> {
    return this.get('getRiskLevels');
  }

  public getRoomsByFacilityId(facilityId: string): Observable<Array<Room>> {
    return this.get(`getRoomsByFacilityId?facilityId=` + facilityId);
  }

  public getSectionRefsByFacilityIds(facilityIdList: Array<string>): Observable<Array<SectionRef>> {
    return this.post('getSectionRefsByFacilityIds', facilityIdList);
  }

  public getSectionNames(facilityIdList: Array<string>): Observable<Array<SectionSummary>> {
    return this.post('getSectionNames', facilityIdList);
  }

  public getSectionsByEquipmentIds(equipmentIdList: Array<string>): Observable<Array<Section>> {
    return this.post('getSectionsByEquipmentIds', equipmentIdList);
  }

  public getSiteRefsForInstallation(installationId: string): Observable<Array<SiteRef>> {
    return this.get(`getSiteRefsForInstallation?installationId=` + installationId);
  }

  public getSpecificationsUnits(): Observable<Array<SpecificationUnit>> {
    return this.get(`getSpecificationUnits`);
  }

  public getSubComponentsForPrime(assetId: string): Observable<Array<Asset>> {
    return this.get(`getSubComponentsForPrime?assetId=` + assetId);
  }

  public getSubComponentsNoPrime(assetId: string, facilityId: string, primeId: string): Observable<Array<Asset>> {
    return this.get(`getSubComponentsNoPrime?assetId=` + assetId + '&facilityId=' + facilityId + '&primeId=' + primeId);
  }

  public getCustomFieldTypes(): Observable<Array<string>> {
    return this.get(`getCustomFieldTypes`);
  }

  public getRcCodes(): Observable<Array<RegulatoryComplianceCodeRef>> {
    return this.get(`getRcCodes`);
  }

  public getRcSubjects(): Observable<Array<RegulatoryComplianceSubject>> {
    return this.get(`getRcSubjects`);
  }

  public getWorkOrderHistoryByAssetId(assetId: string, includeScheduled: boolean, includeUnscheduled: boolean): Observable<WorkOrderHistory[]> {
    return this.get(`getWorkOrderHistoryByAssetId?assetId=` + assetId + `&includeScheduled=` + includeScheduled + `&includeUnscheduled=` + includeUnscheduled);
  }

  public getZonesByFacilityId(id: string): Observable<Array<Zone>> {
    return this.get('getZonesByFacilityId?id=' + id);
  }

  public removeAssetNote(id: string, note: Note) {
    return this.post(`removeAssetNote?id=${id}`, note);
  }

  public removeAttachment(id, fileId) {
    return this.get('removeAttachment?id=' + id + '&fileId=' + fileId);
  }

  public removeEquipment(equipmentIdList: Array<string>): Observable<Array<DeletedEquipment>> {
    return this.post(`removeEquipment?=${equipmentIdList}`, equipmentIdList);
  }

  public removeReferenceDocument(assetId: string, referenceDocument: ReferenceDocument): Observable<Asset> {
    return this.post(`removeReferenceDocument?id=${assetId}`, referenceDocument);
  }

  public removeStandard(assetId: string, standards: Standards): Observable<Asset> {
    return this.post(`removeStandard?id=${assetId}`, standards);
  }

  public removeSubComponents(assetId: string, subComponentIdList: string[]): Observable<Asset> {
    return this.post(`removeSubComponents?id=${assetId}`, subComponentIdList);
  }

  public saveAdditionalInformation(id: string, additionalInformation: AdditionalInformation): Observable<Asset> {
    return this.post(`saveAdditionalInformation?id=${id}`, additionalInformation);
  }

  public saveAssemblyInformation(id: string, assemblyInformation: AssemblyInformation): Observable<Asset> {
    return this.post(`saveAssemblyInformation?id=${id}`, assemblyInformation);
  }

  public saveAssetConditionAssessments(id: string, conditionInformation: AssetConditionInformation): Observable<Asset> {
    return this.post(`saveAssetConditionAssessments?id=${id}`, conditionInformation);
  }

  public saveAssetConditionInformation(id: string, conditionInformation: AssetConditionInformation): Observable<Asset> {
    return this.post(`saveAssetConditionInformation?id=${id}`, conditionInformation);
  }

  public saveAssetCost(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return this.post(`saveAssetCost?id=${id}`, acquisition);
  }

  public saveAssetMaintenanceContractInformation(id: string, maintenanceContractInformation: MaintenanceContractInformation): Observable<Asset> {
    return this.post(`saveAssetMaintenanceContractInformation?id=${id}`, maintenanceContractInformation);
  }

  public saveAssetNote(assetId: string, noteId: Note): Observable<Asset> {
    return this.post(`saveAssetNote?id=${assetId}`, noteId);
  }

  public saveAssetRecord(assetRecord: Asset): Observable<Asset> {
    return this.post('saveAsset', assetRecord);
  }

  public saveAssetWarranty(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return this.post(`saveAssetWarranty?id=${id}`, acquisition);
  }

  public saveAttachment(id, attachmentToSave: Attachment): Observable<Attachment> {
    return this.post('saveAttachment?id=' + id, attachmentToSave);
  }

  public saveAuditInformation(id: string, auditInformation: AuditInformation): Observable<Asset> {
    return this.post(`saveAuditInformation?id=${id}`, auditInformation);
  }

  public saveBulkUpdateRecordStatus(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateRecordStatus', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateRemoveRecords(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateRemoveRecords', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateLocation(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateLocation', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateAssembly(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateAssembly', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateAdditional(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateAdditional', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateAudit(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateAudit', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateCapacities(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateCapacities', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateProductInformation(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateProductInformation', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateCostInformation(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateCostInformation', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateWarrantyInformation(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateWarrantyInformation', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateMaintenanceContractInformation(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateMaintenanceContractInformation', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateCustomFields(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateCustomFields', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateConditionAssessment(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateConditionAssessment', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateConditionInformation(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateConditionInformation', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateSpaceRooms(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateSpaceRooms', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateSpaceZones(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateSpaceZones', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateSpecifications(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateSpecifications', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateHazards(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateHazards', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateReferenceDocuments(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateReferenceDocuments', assetManagementBulkUpdateRequest);
  }

  public saveBulkUpdateStandards(assetManagementBulkUpdateRequest: AssetManagementBulkUpdateRequest): Observable<Array<AssetManagementBulkUpdateResult>> {
    return this.post('saveBulkUpdateStandards', assetManagementBulkUpdateRequest);
  }

  public saveCapacityInformation(id: string, features: Features): Observable<Asset> {
    return this.post(`saveCapacityInformation?id=${id}`, features);
  }

  public saveCustomFieldValues(id: string, customFieldValues: CustomFieldValue[]): Observable<CustomFieldValue[]> {
    return this.post(`saveCustomFieldValues?id=${id}`, customFieldValues);
  }

  public saveEquipmentIdentifier(id: string, identifier: String): Observable<Asset> {
    return this.post(`saveEquipmentIdentifier?id=${id}`, identifier);
  }

  public saveEquipmentTags(id: string, tagRefList: TagRef[]): Observable<Asset> {
    return this.post(`saveEquipmentTags?id=${id}`, tagRefList);
  }

  public saveEquipmentInformation(id: string, equipmentInformation: EquipmentInformation): Observable<Asset> {
    return this.post(`saveEquipmentInformation?id=${id}`, equipmentInformation);
  }

  public saveHazardsInformation(id: string, hazards: String[]): Observable<Asset> {
    return this.post(`saveHazardsInformation?id=${id}`, hazards);
  }

  public saveLocationInformation(id: string, locationInformation: AssetLocationInformation): Observable<Asset> {
    return this.post(`saveLocationInformation?id=${id}`, locationInformation);
  }

  public saveMEProductInformation(id: string, productInformation: ProductInformation): Observable<Asset> {
    return this.post(`saveMEProductInformation?id=${id}`, productInformation);
  }

  public savePartsInformation(id: string, partsInformation: PartsInformation): Observable<Asset> {
    return this.post(`savePartsInformation?id=${id}`, partsInformation);
  }

  public savePartsNote(id: string, noteId: Note): Observable<Asset> {
    return this.post(`savePartsNote?id=${id}`, noteId);
  }

  public savePipelineInformation(id: string, pipelineInformation: PipelineInformation): Observable<Asset> {
    return this.post(`savePipelineInformation?id=${id}`, pipelineInformation);
  }

  public saveRoomsSupported(id: string, roomsToSave: SpaceRef[]): Observable<Asset> {
    return this.post(`saveRoomsSupported?id=${id}`, roomsToSave);
  }

  public saveRPEProductInformation(id: string, realPropertyAsset: RealPropertyAsset): Observable<Asset> {
    return this.post(`saveRPEProductInformation?id=${id}`, realPropertyAsset);
  }

  public saveSpecificationsInformation(id: string, features: Features): Observable<Asset> {
    return this.post(`saveSpecificationsInformation?id=${id}`, features);
  }

  public saveReferenceDocument(assetId: string, referenceDocument: ReferenceDocument): Observable<Asset> {
    return this.post(`saveReferenceDocument?id=${assetId}`, referenceDocument);
  }

  public saveStandard(assetId: string, standards: Standards): Observable<Asset> {
    return this.post(`saveStandard?id=${assetId}`, standards);
  }

  public saveZonesSupported(id: string, zonesToSave: ZoneRef[]): Observable<Asset> {
    return this.post(`saveZonesSupported?id=${id}`, zonesToSave);
  }

  public setAssetActive(assetId: string): Observable<Asset> {
    return this.get(`setAssetActive?assetId=${assetId}`);
  }

  public setAssetInactive(assetId: string): Observable<Asset> {
    return this.get(`setAssetInactive?assetId=${assetId}`);
  }

  public getAssetCostSummaryByAssetId(assetId: string): Observable<AssetCostSummary> {
    return this.get(`getAssetCostSummaryByAssetId?assetId=${assetId}`);
  }

  public getRoomSummariesByFacilityIds(facilityIds: string[]): Observable<RoomSummary[]> {
    return this.post('getRoomSummariesByFacilityIds', facilityIds);
  }

  public getRoomSummariesByIds(roomIds: string[]): Observable<RoomSummary[]> {
    return this.post('getRoomSummariesByIds', roomIds);
  }

  public getZonesByIds(zoneIds: string[]): Observable<Zone[]> {
    return this.post('getZonesByIds', zoneIds);
  }

  public getZonesByFacilityIds(facilityIds: string[]): Observable<Zone[]> {
    return this.post('getZonesByFacilityIds', facilityIds);
  }

  public getProjectsByAssetId(assetId: string): Observable<ProjectSummary[]> {
    return this.get(`getProjectsByAssetId?assetId=${assetId}`);
  }

  public getFloorBySpaceId(spaceId: string): Observable<Floor> {
    return this.get(`getFloorBySpaceId?spaceId=${spaceId}`);
  }

  public getDocumentTypes(): Observable<String[]> {
    return this.get('getDocumentTypes');
  }
}
