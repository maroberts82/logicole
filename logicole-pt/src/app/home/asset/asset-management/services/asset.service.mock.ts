import {Observable, of} from 'rxjs';
import {Asset} from '../models/asset.model';
import {AssetAcquisitionInformation} from '../models/asset-acquisition-information.model';
import {AssetConditionInformation} from '../models/asset-condition-information.model';
import {Specifications} from '../models/specifications.model';
import {Features} from '../models/features.model';
import {AssetLocationInformation} from '../models/asset-location-information.model';
import {AssemblyInformation} from '../models/assembly-information.model';
import {AuditInformation} from '../models/audit-information.model';
import {PartsInformation} from '../models/parts-information.model';
import {EquipmentInformation} from '../models/equipment-information.model';
import {PipelineInformation} from '../models/pipeline-information.model';
import {Note} from '@lc-app-models';
import {RiskLevel} from '../../classification-request/models/risk-level.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {NomenclatureDetail} from '../../classification/nomenclature/models/nomenclature-detail.model';
import {Capacity} from '../models/capacity.model';
import {WorkOrderHistory} from '../../../work-orders/models/work-order-history.model';
import {Facility} from '../../../real-property/models/facility.model';
import {AssetGroup} from '../models/asset-group.model';
import {TextValue} from '../../../../models/text-value.model';
import {Installation} from '../../../real-property/models/installation.model';
import {ConditionEntry} from '../models/conditionEntry.model';
import {CapacityUnit} from '../models/capacity-unit.model';
import {SpecificationUnit} from '../models/specification-unit.model';
import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {CustomFieldRef} from '../../../../models/custom-field-ref.model';
import {RegulatoryComplianceCodeRef} from '../../maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {RegulatoryComplianceSubject} from '../../maintenance-procedures/models/regulatory-compliance-subject.model';
import {ProjectSummary} from '../../../real-property/project/models/project-summary.model';

export class AssetServiceMock {

  public readonly REAL_PROPERTY_EQUIPMENT: string = 'Real Property Equipment';
  public readonly MEDICAL_EQUIPMENT: string = 'Medical Equipment';

  public selectedAsset: Asset = new Asset();
  public selectedAssetGroup: AssetGroup = new AssetGroup();
  public isAssemblyEditing: boolean = false;
  public isAuditEditing: boolean = false;
  public isCapacityEditing: boolean = false;
  public isHazardsEditing: boolean = false;
  public isLocationEditing: boolean = false;
  public isSpecificationsEditing: boolean = false;
  public isProductInformationEditing: boolean = false;
  public isProductCapacityEditing: boolean = false;
  public isProductSpecificationsEditing: boolean = false;
  public isCustomFieldValuesEditing: boolean = false;
  public editingAnyComponent: boolean = false;

  public scheduledMaintList: Array<WorkOrderHistory> = [];
  public unscheduledMaintList: Array<WorkOrderHistory> = [];

  public assetTypeOptions: Array<string> = [];
  public specificationsList: Array<Specifications> = [];
  public specificationsListCopy: Array<Specifications> = [];
  public specificationsListEdit: Array<Specifications> = [];
  public capacityUnits: Capacity[];
  public capacityUnitsOptions: TextValue[];
  public conditionCode: any[];
  public conditionCodeOptions: TextValue[];
  public facility: any[];
  public facilityOptions: TextValue[];
  public zone: any[];
  public zoneOptions: TextValue[];
  public nomenclature: NomenclatureDetail[];
  public nomenclatureOptions: TextValue[];
  public qaQcInspectionMethod: any[];
  public qaQcInspectionMethodOptions: TextValue[];
  public riskFactor: string[] = [];
  public riskFactorOptions: string[] = [];
  public roomNumber: any[];
  public roomNumberOptions: TextValue[];
  public specificationsUnits: Specifications[];
  public specificationsUnitsOptions: TextValue[];
  public nomenclatureInformation = new NomenclatureDetail();
  public productSpecificationsList: Array<Specifications> = [];
  public productSpecificationsListCopy: Array<Specifications> = [];
  public productSpecificationsListEdit: Array<Specifications> = [];

  constructor() {
    this.scheduledMaintList = [];
    this.unscheduledMaintList = [];
  }
  public addAssetNote(assetId: string, note: Note) {
    return of();
  }

  public addPartsNote(partId: string, noteToSave: Note) {
    return of();
  }

  public deletePartsNote(partId: string, noteId: string) {
    return of();
  }

  public getAllActiveInstallations(): Observable<Array<Installation>> {
    return of([new Installation()]);
  }

  public getAssetCustomFieldRefs(): Observable<Array<CustomFieldRef>> {
    return of([]);
  }

  public getAssetRecordById(id: string): Observable<Asset> {
    return of(new Asset());
  }

  public getAssetTypes(): Observable<string[]> {
    return of([]);
  }

  public getAssetSearchResults(searchText: string, searchCriteria: SearchCriterion[], searchFacilityId: string) {
    return of();
  }

  public getAssetsByAssetGroupId(assetGroupId: string): Observable<Array<Asset>> {
    return of([new Asset()]);
  }

  public getFacilitiesForNodeIdentifier(): Observable<Array<Facility>> {
    return of([new Facility()]);
  }

  public getRiskLevels(): Observable<Array<RiskLevel>> {
    return of([new RiskLevel()]);
  }

  public loadCapacityUnits() {
  }

  public loadConditionCodes() {
  }

  public loadFacilities() {
  }

  public loadNomenclatures(assetType: string) {
  }

  public loadQaQcInspectionMethods() {
  }

  public loadRiskFactors() {
  }

  public loadRooms(facilityId: string) {
  }

  public loadSpecificationsUnits() {
  }

  public loadAssetTypes() {
  }

  public loadZones(facilityId: string) {
  }

  public saveAssetRecord(assetRecord: Asset): Observable<Asset> {
    return of(new Asset());
  }

  public setFacilityRefData(facilityNumber: string) {
  }

  public onSpaceRefChange(): void {
  }

  public findFacilityRefId(facilityNumber: string): string {
    return '';
  }

  public findFacilityRefFacilityName(facilityNumber: string): string {
    return '';
  }

  public findSpaceRefId(roomNumber: string): string {
    return '';
  }

  public findSpaceRefLocalName(roomNumber: string): string {
    return '';
  }

  public save() {
  }

  public saveAssetConditionInformation(id: string, conditionInformation: AssetConditionInformation) {
    return of();
  }

  public saveAssetConditionAssessments(id: string, conditionInformation: AssetConditionInformation) {
    return of();
  }

  public saveAssetCost(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveAssetWarranty(id: string, acquisition: AssetAcquisitionInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveAuditInformation(id: string, auditInformation: AuditInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveAssemblyInformation(id: string, assemblyInformation: AssemblyInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveCapacityInformation(id: string, features: Features): Observable<Asset> {
    return of(new Asset());
  }

  public saveHazardsInformation(id: string, hazards: String[]): Observable<Asset> {
    return of(new Asset());
  }

  public saveLocationInformation(id: string, locationInformation: AssetLocationInformation): Observable<Asset> {
    return of(new Asset());
  }

  public saveSpecificationsInformation(id: string, features: Features): Observable<Asset> {
    return of(new Asset());
  }

  public savePartsInformation(id: string, partsInformation: PartsInformation) {
    return of();
  }

  public savePipelineInformation(id: string, pipelineInformation: PipelineInformation) {
    return of();
  }

  public saveEquipmentInformation(id: string, equipmentInformation: EquipmentInformation) {
    return of();
  }

  public savePartsNote(partId: string, noteToSave: Note) {
    return of();
  }

  public saveProductCapacity(id: string, capacity: Capacity): Observable<Asset> {
    return of(new Asset());
  }

  public saveProductSpecifications(id: string, specificationsList: Array<Specifications>) {
    return of([]);
  }

  public getWorkOrderHistoryByAssetId(assetId: string): Observable<Array<WorkOrderHistory>> {
    return of([new WorkOrderHistory()]);
  }

  public getConditionCodes(): Observable<Array<ConditionEntry>> {
    return of([new ConditionEntry()]);
  }

  public getRelatedCauses(): Observable<Array<string>> {
    return of([]);
  }

  public getQaQcInspectionMethods(): Observable<Array<string>> {
    return of([]);
  }

  public getRiskFactors(): Observable<Array<string>> {
    return of([]);
  }

  public getCapacityUnits(): Observable<Array<CapacityUnit>> {
    return of([]);
  }

  public getHazards(): Observable<Array<string>> {
    return of([]);
  }

  public getSpecificationsUnits(): Observable<Array<SpecificationUnit>> {
    return of([]);
  }

  public getRPEManufacturerNames(): Observable<Array<BusinessContactRef>> {
    return of([]);
  }

  public getBusinessContactRefs(isActive: boolean): Observable<BusinessContactRef[]> {
    return of([]);
  }

  public getCustomFieldTypes(): Observable<Array<string>> {
    return of([]);
  }

  public getRcCodes(): Observable<Array<RegulatoryComplianceCodeRef>> {
    return of([]);
  }

  public getRcSubjects(): Observable<Array<RegulatoryComplianceSubject>> {
    return of([]);
  }

  public getProjectsByAssetId(assetId: string): Observable<ProjectSummary[]> {
    return of([]);
  }

}
