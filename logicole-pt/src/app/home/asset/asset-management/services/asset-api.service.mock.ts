import {Observable, of} from 'rxjs';
import {Asset} from '../models/asset.model';
import {AssetAcquisitionInformation} from '../models/asset-acquisition-information.model';
import {ConditionEntry} from '../models/conditionEntry.model';
import {SpaceRef} from '../../../real-property/space/models/space-ref.model';
import {RiskFactor} from '../models/risk-factor.model';
import {RiskLevel} from '../../classification-request/models/risk-level.model';
import {Capacity} from '../models/capacity.model';
import {Specifications} from '../models/specifications.model';
import {EnvironmentHazard} from '../models/environmentHazard.model';
import {Facility} from '../../../real-property/models/facility.model';
import {AssetWarrantyInfo} from '../../asset-warranty-info/models/asset-warranty-info';
import {AssetInventoryStats} from '../../../dashboard/models/asset-inventory-stats';
import {Attachment, Note} from '@lc-app-models';
import {AssetSummary} from '../models/asset-summary.model';
import {Zone} from '../../../real-property/space/models/zone.model';
import {WorkOrderHistory} from '../../../work-orders/models/work-order-history.model';
import {Requirement} from '../../../real-property/requirements/models/requirement.model';
import {SearchInput} from '../../../../models/search-input.model';
import {Installation} from '../../../real-property/models/installation.model';
import {Room} from '../../../real-property/space/models/space.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {WorkOrder} from '../../../work-orders/models/work-order.model';
import {AssemblyInformation} from '../models/assembly-information.model';
import {AssetConditionInformation} from '../models/asset-condition-information.model';
import {AuditInformation} from '../models/audit-information.model';
import {Features} from '../models/features.model';
import {EquipmentInformation} from '../models/equipment-information.model';
import {AssetLocationInformation} from '../models/asset-location-information.model';
import {PartsInformation} from '../models/parts-information.model';
import {PipelineInformation} from '../models/pipeline-information.model';
import {ProductInformation} from '../models/product-information.model';
import {AssetBusinessContact} from '../models/asset-business-contact.model';
import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {RegulatoryComplianceCodeRef} from '../../maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {RegulatoryComplianceSubject} from '../../maintenance-procedures/models/regulatory-compliance-subject.model';
import {PrimeComponent} from '../models/prime-component.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {SectionSummary} from '../../../real-property/section/models/section-summary.model';
import {TagRef} from '../../../../models/tag-ref.model';
import {RealPropertyAsset} from '../models/real-property-asset.model';
import {BusinessContact} from '../../../utilities/business-contacts/models/business-contact.model';
import {AssetCostSummary} from '../models/asset-cost-summary.model';
import {CustomFieldValue} from '../../../../models/custom-field-value.model';
import {ReferenceDocument} from '../models/reference-document.model';
import {CustomFieldRef} from '../../../../models/custom-field-ref.model';
import {AdditionalInformation} from '../models/additional-information.model';
import {Section} from '../../../real-property/section/models/section.model';
import {SectionRef} from '../../../real-property/section/models/section-ref.model';
import {ProjectSummary} from '../../../real-property/project/models/project-summary.model';
import {Floor} from '../../../real-property/space/models/floor.model';

export class AssetApiServiceMock {

  constructor() {
  }

  public addAssetNote(assetId: string, noteToSave: Note): Observable<Asset> {
    return of(new Asset());
  }

  public addPartsNote(id: string, noteId: Note): Observable<Asset> {
    return of(new Asset());
  }

  public addReferenceDocument(assetId: string, referenceDocument: ReferenceDocument): Observable<Asset> {
    return of(new Asset());
  }

  public addSubComponents(assetId: string, subComponentIdList: string[]): Observable<Asset> {
    return of(new Asset());
  }

  public createDeficiencyWorkOrder(assetId: string): Observable<WorkOrder> {
    return of(new WorkOrder());
  }

  public createRequirementFromAsset(assetId: string): Observable<Requirement> {
    return of(new Requirement());
  }

  public deletePartsNote(id: string, noteId: string): Observable<Asset> {
    return of(new Asset());
  }

  public getActiveRequirementCountByAsset(assetId: string): Observable<number> {
    return of(1);
  }

  public getAllActiveInstallations(): Observable<Array<Installation>> {
    return of([new Installation()]);
  }

  public getAssetAge(id: string): Observable<number> {
    return of(0);
  }

  public getAssetCustomFieldRefs(): Observable<Array<CustomFieldRef>> {
    return of([]);
  }

  public getAssetContactByBusinessContactId(businessContactId: string): Observable<AssetBusinessContact> {
    return of(new AssetBusinessContact());
  }

  public getAssetContactByContactId(contactId: string): Observable<AssetBusinessContact> {
    return of(new AssetBusinessContact());
  }

  public getAssetInventoryStats(): Observable<AssetInventoryStats> {
    const stats: AssetInventoryStats = new AssetInventoryStats();
    stats.partsWarrantyDaysRemainingConfig1 = 0;
    stats.partsWarrantyDaysRemainingConfig2 = 0;
    stats.laborWarrantyDaysRemainingConfig1 = 0;
    stats.laborWarrantyDaysRemainingConfig2 = 0;
    stats.laborWarrantyCount1 = 0;
    stats.laborWarrantyCount2 = 0;
    stats.partsWarrantyCount1 = 0;
    stats.partsWarrantyCount2 = 0;
    return of(new AssetInventoryStats());
  }

  public getAssetLifeRemaining(id: string): Observable<number> {
    return of(0);
  }

  public getAssetsByAssetGroupId(assetGroupId: string): Observable<Array<Asset>> {
    return of([]);
  }

  public getRpeAssetsWithNoAssetGroup(nomenclatureId: string, facilityId: string): Observable<Array<Asset>> {
    return of([new Asset()]);
  }

  public getAssetTags(): Observable<Array<TagRef>> {
    return of([]);
  }

  public getAssetsByWarrantyInfo(assetWarrantyType: string, daysRemainingCheck: number): Observable<Array<AssetWarrantyInfo>> {
    return of([new AssetWarrantyInfo()]);
  }

  public getAssetRecordById(id: string): Observable<Asset> {
    return of(new Asset());
  }

  public getAssetSearchResults(searchText: string): Observable<Array<Asset>> {
    return of([new Asset()]);
  }

  public getAssetSearchResultsByRoomId(roomId: string, searchInput: SearchInput): Observable<Array<Asset>> {
    return of([new Asset()]);
  }

  public getAssetTypes(): Observable<Array<string>> {
    return of([]);
  }

  public getBusinessContactRefs(isActive: boolean): Observable<BusinessContactRef[]> {
    return of([new BusinessContactRef()]);
  }

  public getBusinessContacts(isActive: boolean): Observable<BusinessContact[]> {
    return of([new BusinessContact()]);
  }

  public getCapacityUnits(): Observable<Array<Capacity>> {
    return of([new Capacity()]);
  }

  public getConditionCodes(): Observable<Array<ConditionEntry>> {
    return of([new ConditionEntry()]);
  }

  public getFacilitiesForNodeIdentifier(): Observable<Array<Facility>> {
    return of([new Facility()]);
  }

  public getActiveFacilitiesBySiteUid(): Observable<Array<FacilitySummary>> {
    return of([new FacilitySummary()]);
  }

  public getHazards(): Observable<Array<EnvironmentHazard>> {
    return of([new EnvironmentHazard()]);
  }

  public getMaxAttachmentSize() {
    return of(1);
  }

  public getMaxUploadSize() {
    return of(1);
  }

  public getMEManufacturerNames(): Observable<Array<string>> {
    return of([]);
  }

  public getMedicalEquipmentNomenclatures(): Observable<any> {
    return of([new Object()]);
  }

  public getPrimeComponents(assetId: string): Observable<Array<PrimeComponent>> {
    return of([new PrimeComponent()]);
  }

  public getQaQcInspectionMethods(): Observable<Array<String>> {
    return of([]);
  }

  public getRcCodes(): Observable<Array<RegulatoryComplianceCodeRef>> {
    return of([]);
  }

  public getRcSubjects(): Observable<Array<RegulatoryComplianceSubject>> {
    return of([]);
  }

  public getRelatedCauses(): Observable<Array<string>> {
    return of([]);
  }

  public getRiskFactors(): Observable<Array<RiskFactor>> {
    return of([new RiskFactor()]);
  }

  public getRiskLevels(): Observable<Array<RiskLevel>> {
    return of([]);
  }

  public getRoomNumbers(): Observable<Array<SpaceRef>> {
    return of([new SpaceRef()]);
  }

  public getRoomsByFacilityId(facilityId: string): Observable<Array<Room>> {
    return of([new Room()]);
  }

  public getRPEManufacturerNames(): Observable<Array<BusinessContactRef>> {
    return of([new BusinessContactRef()]);
  }

  public getSectionsByEquipmentIds(equipmentIdList: Array<string>): Observable<Array<Section>> {
    return of([]);
  }

  public getSectionRefsByFacilityIds(facilityIdList: Array<string>): Observable<Array<SectionRef>> {
    return of([]);
  }

  public getSectionNames(facilityIdList: Array<string>): Observable<Array<SectionSummary>> {
    return of([new SectionSummary()]);
  }

  public getSiteRefsForInstallation(installationId: string): Observable<Array<SiteRef>> {
    return of([new SiteRef()]);
  }

  public getSpecificationsUnits(): Observable<Array<Specifications>> {
    return of([new Specifications()]);
  }

  public getSubComponentsForPrime(assetId: string): Observable<Array<Asset>> {
    return of([]);
  }

  public getSubComponentsNoPrime(assetId: string, facilityId: string): Observable<Array<Asset>> {
    return of([]);
  }

  public getRpieAssetsForSpace(facilityId: string, roomId: string): Observable<Array<AssetSummary>> {
    return of([]);
  }

  public getWorkOrderHistoryByAssetId(assetId: string, includeScheduled: boolean, includeUnscheduled: boolean): Observable<WorkOrderHistory[]> {
    return of([]);
  }

  public getZonesByFacilityId(id: string): Observable<Array<Zone>> {
    return of([]);
  }

  public removeAssetNote(assetId: string, noteToSave: Note): Observable<Asset> {
    return of(new Asset());
  }

  public removeReferenceDocument(assetId: string, referenceDocument: ReferenceDocument): Observable<Asset> {
    return of(new Asset());
  }

  public removeSubComponents(assetId: string, subComponentIdList: string[]): Observable<Asset> {
    return of(new Asset());
  }

  public saveAdditionalInformation(id: string, additionalInformation: AdditionalInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveAssemblyInformation(id: string, assemblyInformation: AssemblyInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveAssetConditionAssessments(id: string, conditionInformation: AssetConditionInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveAssetConditionInformation(id: string, conditionInformation: AssetConditionInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveAssetCost(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveAssetNote(assetId: string, noteToSave: Note): Observable<Asset> {
    return of(new Asset());
  }

  public saveAssetRecord(assetRecord: Asset): Observable<Asset> {
    return of(new Asset());
  }

  public saveAssetWarranty(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveAttachment(id, attachmentToSave: Attachment): Observable<Attachment> {
    return of(new Attachment());
  }

  public saveAuditInformation(id: string, auditInformation: AuditInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveCapacityInformation(id: string, features: Features): Observable<Asset> {
    return of(new Asset());
  }

  public saveEquipmentInformation(id: string, equipmentInformation: EquipmentInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveEquipmentIdentifier(id: string, identifier: String): Observable<Asset> {
    return of(new Asset());
  }

  public saveEquipmentTags(id: string, tagRefList: TagRef[]): Observable<Asset> {
    return of(new Asset());
  }

  public saveHazardsInformation(id: string, hazards: String[]): Observable<Asset> {
    return of(new Asset());
  }

  public saveLocationInformation(id: string, locationInformation: AssetLocationInformation): Observable<Asset> {
    return of(new Asset());
  }

  public savePartsInformation(id: string, partsInformation: PartsInformation): Observable<Asset> {
    return of(new Asset());
  }

  public savePartsNote(id: string, noteId: Note): Observable<Asset> {
    return of(new Asset());
  }

  public savePipelineInformation(id: string, pipelineInformation: PipelineInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveProductCapacity(id: string, capacity: Capacity): Observable<Asset> {
    return of(new Asset());
  }

  public saveMEProductInformation(id: string, productInformation: ProductInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveReferenceDocument(assetId: string, referenceDocument: ReferenceDocument): Observable<Asset> {
    return of(new Asset());
  }

  public saveRPEProductInformation(id: string, realPropertyAsset: RealPropertyAsset): Observable<Asset> {
    return of(new Asset());
  }

  public saveProductSpecifications(id: string, specificationsList: Array<Specifications>): Observable<Asset> {
    return of(new Asset());
  }

  public saveSpecificationsInformation(id: string, features: Features): Observable<Asset> {
    return of(new Asset());
  }

  public setAssetActive(assetId: string): Observable<Asset> {
    return of(new Asset());
  }

  public getAssetCostSummaryByAssetId(assetId: string): Observable<AssetCostSummary> {
    return of(new AssetCostSummary());
  }

  public setAssetInactive(assetId: string): Observable<Asset> {
    return of(new Asset());
  }

  public getAllCustomFieldValues(id: string): Observable<CustomFieldValue[]> {
    return of([]);
  }

  public getProjectsByAssetId(assetId: string): Observable<ProjectSummary[]> {
    return of([]);
  }

  public getFloorBySpaceId(spaceId: string): Observable<Floor> {
    return of(new Floor());
  }

  public getDocumentTypes(): Observable<string[]> {
    return of([]);
  }
}
