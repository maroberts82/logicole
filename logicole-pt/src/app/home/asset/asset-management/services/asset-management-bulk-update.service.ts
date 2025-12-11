import {Injectable} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../services/util.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {AssetSearchResult} from '../models/asset-search-result.model';
import {AssetApiService} from './asset-api.service';
import {AssetService} from './asset.service';
import {AssetManagementBulkUpdateResult} from '../models/asset-management-bulk-update-result.model';
import {AssetManagementBulkUpdateRequest} from '../models/asset-management-bulk-update-request.model';
import {CapacitiesBulkUpdate} from '../models/capacities-bulk-update.model';
import {TextValue} from '../../../../models/text-value.model';
import {AssetLocationInformation} from '../models/asset-location-information.model';
import {BehaviorSubject, Observable} from 'rxjs';
import {AssetConditionAssessment} from '../models/asset-condition-assessment.model';
import {SpecificationsBulkUpdate} from '../models/specifications-bulk-update.model';
import {HazardsBulkUpdate} from '../models/hazards-bulk-update.model';
import {BusinessContactRef} from '../../../utilities/business-contacts/models/business-contact-ref.model';
import {Asset} from '../models/asset.model';
import {SectionSummary} from '../../../real-property/section/models/section-summary.model';
import {PrimeComponent} from '../models/prime-component.model';
import {CustomFieldValue} from '../../../../models/custom-field-value.model';
import {Contact} from '@lc-app-models';
import {ReferenceBulkUpdate} from '../models/reference-bulk-update.model';
import {StandardsBulkUpdate} from '../models/standards-bulk-update.model';
import {RoomSummary} from '../../../real-property/space/models/room-summary.model';
import {Zone} from '../../../real-property/space/models/zone.model';
import {BusinessContact} from '../../../utilities/business-contacts/models/business-contact.model';
import {AssetGroupSearchResults} from '../models/asset-group-search-results.model';
import {SpaceBulkUpdate} from '../models/space-bulk-update';
import {ZonesBulkUpdate} from '../models/zones-bulk-update';
import {MedicalEquipmentSearchResults} from '../../medical-equipment/models/medical-equipment-search-results.model';
import {MedicalEquipmentAssetLoanSearchResults} from '../../medical-equipment/models/medical-equipment-asset-loan-search-results.model';
import {ManufacturerSearch} from '../../classification/manufacturer/models/manufacturer-search.model';
import {NomenclatureSearch} from '../../classification/nomenclature/models/nomenclature-search.model';

@Injectable()
export class AssetManagementBulkUpdateService {

  public selectedAssets: Array<AssetSearchResult> = [];
  public selectedEquipmentGroups: Array<AssetGroupSearchResults> = [];
  public selectedManufacturers: Array<ManufacturerSearch> = [];
  public selectedNomenclatures: Array<NomenclatureSearch> = [];
  public selectedMELoans: Array<MedicalEquipmentAssetLoanSearchResults> = [];
  public selectedMEs: Array<MedicalEquipmentSearchResults> = [];

  public refreshSpaceRoomsList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshSpaceZonesList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  // BULK UPDATE TYPES
  public RECORD_STATUS_TYPE: string = 'Record Status';
  public REMOVE_RECORDS_TYPE: string = 'Remove Equipment Records';
  public MAIN_TYPE: string = 'Main';
  public LOCATION_TYPE: string = 'Location';
  public ASSEMBLY_TYPE: string = 'Assembly';
  public ADDITIONAL_TYPE: string = 'Additional';
  public AUDIT_TYPE: string = 'Audit';
  public PRODUCT_INFORMATION_TYPE: string = 'Product Information';
  public COST_INFORMATION_TYPE: string = 'Cost Information';
  public WARRANTY_INFORMATION_TYPE: string = 'Warranty Information';
  public MAINTENANCE_CONTRACT_INFORMATION_TYPE: string = 'Maintenance Contract Information';
  public CUSTOM_FIELDS_TYPE: string = 'Custom Fields';
  public CONDITION_TYPE: string = 'Condition';
  public CONDITION_INFORMATION_TYPE: string = 'Condition Information';
  public CONDITION_ASSESSMENT_TYPE: string = 'Condition Assessment';
  public CAPACITIES_TYPE: string = 'Capacities';
  public SPACE_ROOMS_TYPE: string = 'Rooms Area Supported';
  public SPACE_ZONES_TYPE: string = 'Zones Area Supported';
  public SPECIFICATIONS_TYPE: string = 'Specifications';
  public HAZARDS_TYPE: string = 'Hazards';
  public REFERENCE_DOCUMENT_TYPE: string = 'References';
  public STANDARDS_TYPE: string = 'Standards';

  // BULK UPDATE FIELDS
  public RECORD_STATUS_FIELD: string = 'Record Status';
  public ROOM_NUMBER_FIELD: string = 'Room Number';
  public OTHER_LOCATION_FIELD: string = 'Other Location';
  public ZONE_FIELD: string = 'Zone';
  public ASSEMBLY_NOMENCLATURE_FIELD: string = 'Nomenclature';
  public ASSEMBLY_ENGINEERING_RPE_EQUIPMENT_ID_FIELD: string = 'Engineering Real Property Equipment ID';
  public ASSEMBLY_SECTION_NAME_FIELD: string = 'Section Name';
  public ASSEMBLY_BARCODE_FIELD: string = 'Barcode Number';
  public ASSEMBLY_PRIME_COMPONENT_FIELD: string = 'Prime Component';
  public ASSEMBLY_PM_SCHEDULE_REQUIRED_FIELD: string = 'PM Schedule Required';
  public ASSEMBLY_PM_PERFORMED_WITH_PRIME_COMPONENT_FIELD: string = 'PM Performed With Prime Component';
  public ASSEMBLY_REAL_PROPERTY_EQUIPMENT_SPARE_FIELD: string = 'Real Property Equipment Spare';
  public AUDIT_RISK_FACTOR_FIELD: string = 'Risk Factor';
  public AUDIT_QA_INSPECTION_METHOD_FIELD: string = 'Quality Assurance Inspection Method';
  public AUDIT_QC_INSPECTION_METHOD_FIELD: string = 'Quality Control Inspection Method';
  public AUDIT_DATA_FIELD: string = 'Audit Data';
  public AUDIT_BY_FIELD: string = 'Audit By';
  public AUDIT_DATE_FIELD: string = 'Audit Date';
  public CAPACITIES_FIELD: string = 'Capacities';
  public SPECIFICATIONS_FIELD: string = 'Specifications';
  public HAZARDS_FIELD: string = 'Hazards';
  public INSTALL_DATE_FIELD: string = 'Install / Major Upgrade Date';
  public LIFE_EXPECTANCY_FIELD: string = 'Life Expectancy (Years)';
  public CONDITION_ASSESSMENT_REQUIRED_FIELD: string = 'Condition Assessment Required';
  public CONDITION_ASSESSMENT_FIELD: string = 'Condition Assessment';
  public CONDITION_ASSESSMENT_ORGANIZATION_FIELD: string = 'Assessment Organization/Contact';
  public CONDITION_ASSESSMENT_POINT_OF_CONTACT_FIELD: string = 'Contact';
  public CONDITION_ASSESSMENT_CONDITION_CODE_FIELD: string = 'Condition Code';
  public CONDITION_ASSESSMENT_CONDITION_DATE_FIELD: string = 'Condition Date';
  public CONDITION_ASSESSMENT_RELATED_CAUSE_FIELD: string = 'Related Cause';
  public ACQUISITION_COST_FIELD: string = 'Acquisition Cost';
  public PRODUCT_MANUFACTURER_NAME_FIELD: string = 'Manufacturer Name';
  public PRODUCT_MANUFACTURER_SERIAL_NUMBER_FIELD: string = 'Manufacturer Serial Number';
  public PRODUCT_MODEL_NUMBER_FIELD: string = 'Model Number';
  public PRODUCT_CATALOG_NUMBER_FIELD: string = 'Catalog Number';
  public MAINTENANCE_CONTRACT_NUMBER_FIELD: string = 'Maintenance Contract Number';
  public MAINTENANCE_CONTRACT_TITLE_FIELD: string = 'Maintenance Contract Title';
  public MAINTENANCE_CONTRACTOR_FIELD: string = 'Maintenance Contractor';
  public MAINTENANCE_CONTRACT_START_DATE_FIELD: string = 'Maintenance Contract Start Date';
  public MAINTENANCE_CONTRACT_END_DATE_FIELD: string = 'Maintenance Contract End Date';
  public EQUIPMENT_IDENTIFIER_FIELD: string = 'Equipment Identifier';
  public SPACE_ROOMS_FIELD: string = 'Rooms';
  public SPACE_ZONES_FIELD: string = 'Zones';
  public WARRANTY_PURCHASE_ORDER_NUMBER_FIELD: string = 'Purchase Order Number';
  public WARRANTY_VENDOR_CONTACT_FIELD: string = 'Vendor Contact';
  public WARRANTY_START_DATE_FIELD: string = 'Warranty Start Date';
  public WARRANTY_LABOR_DURATION_FIELD: string = 'Labor Duration';
  public WARRANTY_PARTS_DURATION_FIELD: string = 'Parts Duration';
  public COST_INFORMATION_REPLACEMENT_COST_FIELD: string = 'Replacement Cost';
  public REFERENCE_DOCUMENT_FIELD: string = 'References';
  public STANDARDS_FIELD: string = 'Standards';

  // BULK UPDATE FIELD LABELS
  public recordStatusFieldLabel: string = 'Record Status';
  public assemblyBarcodeFieldLabel: string = 'Barcode';

  public specificationUnitLabel: string = 'Unit Of Measure';
  public specificationValueLabel: string = 'Value';
  public capacityUnitLabel: string = 'Unit Of Measure';
  public capacityValueLabel: string = 'Value';
  public hazardLabel: string = 'Hazard';

  public referenceTextLabel: string = 'Text';
  public referenceTextUpdateLabel: string = 'Update Text';

  public standardsRcComplianceCodeLabel: string = 'Regulatory Compliance Code Standard';
  public standardsRcComplianceSubjectLabel: string = 'Regulatory Compliance Subject';
  public standardsParagraphNumber: string = 'Paragraph Number';
  public standardsParagraphText: string = 'Paragraph Text';

  public spaceLabel: string = 'Rooms Supported';
  public zoneLabel: string = 'Zones Supported';

  // CUSTOM FIELD TYPES
  public CUSTOM_FIELD_TYPE_STRING = 'String';
  public CUSTOM_FIELD_TYPE_INTEGER = 'Integer';
  public CUSTOM_FIELD_TYPE_DATE = 'Date';
  public CUSTOM_FIELD_TYPE_CURRENCY = 'Currency';

  // BULK UPDATE FIELD VALUE OPTIONS
  public RECORD_STATUS_ACTIVE = 'Active';
  public RECORD_STATUS_INACTIVE = 'Inactive';
  public REMOVE_RECORDS_TRUE = 'True';

  public selectedBulkUpdateType: string = null;

  // BULK UPDATE FIELD SELECTED
  public isRecordStatusFieldSelected: boolean = false;
  public isRemoveRecordsFieldSelected: boolean = false;
  public isLocationFieldSelected: boolean = false;
  public isRoomNumberFieldSelected: boolean = false;
  public isOtherLocationFieldSelected: boolean = false;
  public isZoneFieldSelected: boolean = false;
  public isAssemblyNomenclatureFieldSelected: boolean = false;
  public isAssemblySectionNameFieldSelected: boolean = false;
  public isAssemblyBarcodeFieldSelected: boolean = false;
  public isAssemblyPrimeComponentFieldSelected: boolean = false;
  public isAssemblyPmScheduleRequiredFieldSelected: boolean = false;
  public isAssemblyPmPerformedWithPrimeComponentFieldSelected: boolean = false;
  public isAssemblyEngineeringRpeId: boolean = false;
  public isAssemblyRealPropertyEquipmentSpareFieldSelected: boolean = false;
  public isAuditRiskFactorFieldSelected: boolean = false;
  public isAuditQaInspectionMethodFieldSelected: boolean = false;
  public isAuditQcInspectionMethodFieldSelected: boolean = false;
  public isAuditByFieldSelected: boolean = false;
  public isAuditDateFieldSelected: boolean = false;
  public isCapacitiesFieldSelected: boolean = false;
  public isSpecificationsFieldSelected: boolean = false;
  public isCustomFieldsFieldSelected: boolean = false;
  public isHazardsFieldSelected: boolean = false;
  public isInstallDateFieldSelected: boolean = false;
  public isLifeExpectancyFieldSelected: boolean = false;
  public isConditionAssessmentRequiredFieldSelected: boolean = false;
  public isConditionAssessmentFieldSelected: boolean = false;
  public isConditionAssessmentCodeFieldSelected: boolean = false;
  public isConditionAssessmentDateFieldSelected: boolean = false;
  public isConditionAssessmentOrganizationFieldSelected: boolean = false;
  public isConditionAssessmentPointOfContactFieldSelected: boolean = false;
  public isConditionAssessmentConditionDateFieldSelected: boolean = false;
  public isConditionAssessmentRelatedCauseFieldSelected: boolean = false;
  public isAcquisitionCostFieldSelected: boolean = false;
  public isProductManufacturerNameFieldSelected: boolean = false;
  public isProductManufacturerSerialNumberFieldSelected: boolean = false;
  public isProductModelNumberFieldSelected: boolean = false;
  public isProductCatalogNumberFieldSelected: boolean = false;
  public isMaintenanceContractNumberFieldSelected: boolean = false;
  public isMaintenanceContractTitleFieldSelected: boolean = false;
  public isMaintenanceContractorFieldSelected: boolean = false;
  public isMaintenanceContractStartDateFieldSelected: boolean = false;
  public isMaintenanceContractEndDateFieldSelected: boolean = false;
  public isEquipmentIdentifierFieldSelected: boolean = false;
  public isSpaceRoomsFieldSelected: boolean = false;
  public isSpaceZonesFieldSelected: boolean = false;
  public isWarrantyPurchaseOrderNumberFieldSelected: boolean = false;
  public isWarrantyVendorContactFieldSelected: boolean = false;
  public isWarrantyStartDateFieldSelected: boolean = false;
  public isWarrantyLaborDurationFieldSelected: boolean = false;
  public isWarrantyPartsDurationFieldSelected: boolean = false;
  public isCostInformationReplacementCostFieldSelected: boolean = false;
  public isReferenceDocumentFieldSelected: boolean = false;
  public isStandardsFieldSelected: boolean = false;

  public disableAssemblyType: boolean = false;
  public disableAdditionalType: boolean = false;
  public disableAuditType: boolean = false;
  public disableCapacitiesType: boolean = false;
  public disableConditionAssessmentType: boolean = false;
  public disableConditionInformationType: boolean = false;
  public disableCostInformationType: boolean = false;
  public disableCustomFieldsType: boolean = false;
  public disableHazardsType: boolean = false;
  public disableLocationType: boolean = false;
  public disableMaintenanceContractType: boolean = false;
  public disableProductInformationType: boolean = false;
  public disableSpaceRoomsType: boolean = false;
  public disableSpecificationsType: boolean = false;
  public disableWarrantyInfoType: boolean = false;
  public disableReferenceType: boolean = false;
  public disableStandardsType: boolean = false;
  public disableSpaceZonesType: boolean = false;

  // BULK UPDATE UPDATED FIELD VALUES
  public recordStatusUpdatedValue: string = null;
  public removeRecordsUpdatedValue: boolean = false;
  public locationUpdatedValue: AssetLocationInformation = new AssetLocationInformation();
  public spaceRefIdUpdatedValue: string = null;
  public roomNumberName: string = null;
  public otherLocationUpdatedValue: string = null;
  public zoneUpdatedValue: string = null;
  public zoneIdUpdatedValue: string = null;
  public assemblyNomenclatureUpdatedValue: TextValue = null;
  public assemblySectionNameUpdatedValue: SectionSummary = null;
  public assemblyBarcodeUpdatedValue: string = null;
  public assemblyPrimeComponentUpdatedValue: PrimeComponent = null;
  public assemblyPmScheduleRequiredUpdatedValue: Boolean = false;
  public assemblyPmPerformedWithPrimeComponentUpdatedValue: Boolean = false;
  public assemblyEngineeringRpeIdUpdatedValue: string = null;
  public assemblyRealPropertyEquipmentSpareUpdatedValue: string = null;
  public auditRiskFactorFieldUpdatedValue: string = null;
  public auditQaInspectionMethodUpdatedValue: string = null;
  public auditQcInspectionMethodUpdatedValue: string = null;
  public auditByUpdatedValue: string = null;
  public auditDateUpdatedValue: Date = null;
  public capacitiesUpdatedValue: Array<CapacitiesBulkUpdate> = [];
  public hazardsUpdatedValue: Array<HazardsBulkUpdate> = [];
  public installDateUpdatedValue: Date = null;
  public lifeExpectancyUpdatedValue: string = null;
  public specificationsUpdatedValue: Array<SpecificationsBulkUpdate> = [];
  public customFieldsUpdatedValue: Array<CustomFieldValue> = [];
  public customFieldsUpdatedValueMap: Map<string, CustomFieldValue> = new Map();
  public conditionAssessmentRequiredUpdatedValue: Boolean = false;
  public conditionAssessmentCodeUpdatedValue: string = null;
  public conditionAssessmentDateUpdatedValue: Date = null;
  public conditionAssessmentOrganizationUpdatedValue: string = null;
  public conditionAssessmentPointOfContactUpdatedValue: string = null;
  public conditionAssessmentConditionCodeUpdatedValue: string = null;
  public conditionAssessmentConditionDateUpdatedValue: string = null;
  public conditionAssessmentRelatedCauseUpdatedValue: string = null;
  public acquisitionCostUpdatedValue: number = null;
  public productManufacturerNameUpdatedValue: BusinessContactRef = null;
  public productManufacturerSerialNumberUpdatedValue: string = null;
  public productModelNumberUpdatedValue: string = null;
  public productCatalogNumberUpdatedValue: string = null;
  public maintenanceContractNumberUpdatedValue: string = null;
  public maintenanceContractTitleUpdatedValue: string = null;
  public maintenanceContractorUpdatedValue: string = null;
  public maintenanceContractStartDateUpdatedValue: Date = null;
  public maintenanceContractEndDateUpdatedValue: Date = null;
  public equipmentIdentifierUpdatedValue: Date = null;
  public spaceRoomsUpdatedValue: Array<SpaceBulkUpdate> = [];
  public spaceZonesUpdatedValue: Array<ZonesBulkUpdate> = [];
  public spaceRoomsSelectedRoomSummaries: Array<RoomSummary> = null;
  public spaceZonesSelectedZones: Array<Zone> = null;
  public warrantyPurchaseOrderNumberUpdatedValue: Date = null;
  public warrantyVendorRefUpdatedValue: BusinessContactRef = null;
  public warrantyContactUpdatedValue: Contact = null;
  public warrantyContactUpdatedValueText: string = null;
  public warrantyStartDateUpdatedValue: Date = null;
  public warrantyLaborDurationUpdatedValue: number = null;
  public warrantyLaborCalendarTypeUpdatedValue: string = null;
  public warrantyPartsDurationUpdatedValue: number = null;
  public warrantyPartsCalendarTypeUpdatedValue: string = null;
  public costInformationReplacementCostUpdatedValue: number = null;
  public referencesUpdatedValues: Array<ReferenceBulkUpdate> = [];
  public standardsUpdatedValues: Array<StandardsBulkUpdate> = [];

  public businessContacts: Array<BusinessContact> = [];

  public conditionAssessmentUpdatedValue: AssetConditionAssessment = new AssetConditionAssessment();

  public updateActionList: TextValue[] = [
    {'text': 'Add', 'value': 'ADD'},
    {'text': 'Remove', 'value': 'REMOVE'},
    {'text': 'Update', 'value': 'UPDATE'}
  ];

  public updateActionListMinusUpdate: TextValue[] = [
    {'text': 'Add', 'value': 'ADD'},
    {'text': 'Remove', 'value': 'REMOVE'}
  ];

  constructor(private logger: LoggerService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private assetService: AssetService,
              private assetApiService: AssetApiService) {
    this.logger.debug(`starting AssetManagementBulkUpdateService`);
  }

  public hasSelectedAssets(): boolean {
    return this.selectedAssets && this.selectedAssets.length > 0;
  }

  public clearBulkUpdateFields() {
    this.isRecordStatusFieldSelected = false;
    this.isRemoveRecordsFieldSelected = false;
    this.isLocationFieldSelected = false;
    this.isRoomNumberFieldSelected = false;
    this.isZoneFieldSelected = false;
    this.isOtherLocationFieldSelected = false;
    this.isAssemblyNomenclatureFieldSelected = false;
    this.isAssemblyBarcodeFieldSelected = false;
    this.isAssemblyPrimeComponentFieldSelected = false;
    this.isAssemblyPmScheduleRequiredFieldSelected = false;
    this.isAssemblyPmPerformedWithPrimeComponentFieldSelected = false;
    this.isAssemblyEngineeringRpeId = false;
    this.isAssemblyRealPropertyEquipmentSpareFieldSelected = false;
    this.isAssemblySectionNameFieldSelected = false;
    this.isAuditRiskFactorFieldSelected = false;
    this.isAuditByFieldSelected = false;
    this.isAuditDateFieldSelected = false;
    this.isAuditQaInspectionMethodFieldSelected = false;
    this.isAuditQcInspectionMethodFieldSelected = false;
    this.isAcquisitionCostFieldSelected = false;
    this.isProductManufacturerNameFieldSelected = false;
    this.isProductManufacturerSerialNumberFieldSelected = false;
    this.isProductModelNumberFieldSelected = false;
    this.isProductCatalogNumberFieldSelected = false;
    this.isInstallDateFieldSelected = false;
    this.isLifeExpectancyFieldSelected = false;
    this.isConditionAssessmentRequiredFieldSelected = false;
    this.isConditionAssessmentCodeFieldSelected = false;
    this.isConditionAssessmentDateFieldSelected = false;
    this.isConditionAssessmentOrganizationFieldSelected = false;
    this.isConditionAssessmentPointOfContactFieldSelected = false;
    this.isConditionAssessmentConditionDateFieldSelected = false;
    this.isConditionAssessmentRelatedCauseFieldSelected = false;
    this.isCustomFieldsFieldSelected = false;
    this.isCapacitiesFieldSelected = false;
    this.isHazardsFieldSelected = false;
    this.isSpecificationsFieldSelected = false;
    this.isMaintenanceContractNumberFieldSelected = false;
    this.isMaintenanceContractorFieldSelected = false;
    this.isMaintenanceContractStartDateFieldSelected = false;
    this.isMaintenanceContractTitleFieldSelected = false;
    this.isMaintenanceContractEndDateFieldSelected = false;
    this.isEquipmentIdentifierFieldSelected = false;
    this.isCostInformationReplacementCostFieldSelected = false;
    this.isSpaceRoomsFieldSelected = false;
    this.isSpaceZonesFieldSelected = false;
    this.isWarrantyPurchaseOrderNumberFieldSelected = false;
    this.isWarrantyVendorContactFieldSelected = false;
    this.isWarrantyStartDateFieldSelected = false;
    this.isWarrantyLaborDurationFieldSelected = false;
    this.isWarrantyPartsDurationFieldSelected = false;
    this.isReferenceDocumentFieldSelected = false;
    this.isStandardsFieldSelected = false;
    this.assemblyNomenclatureUpdatedValue = null;
    this.assemblyBarcodeUpdatedValue = null;
    this.assemblyPrimeComponentUpdatedValue = null;
    this.auditRiskFactorFieldUpdatedValue = null;
    this.auditQaInspectionMethodUpdatedValue = null;
    this.auditQcInspectionMethodUpdatedValue = null;
    this.installDateUpdatedValue = null;
    this.lifeExpectancyUpdatedValue = null;
    this.conditionAssessmentRequiredUpdatedValue = false;
    this.conditionAssessmentCodeUpdatedValue = null;
    this.conditionAssessmentDateUpdatedValue = null;
    this.conditionAssessmentOrganizationUpdatedValue = null;
    this.conditionAssessmentPointOfContactUpdatedValue = null;
    this.conditionAssessmentConditionCodeUpdatedValue = null;
    this.conditionAssessmentConditionDateUpdatedValue = null;
    this.conditionAssessmentRelatedCauseUpdatedValue = null;
    this.customFieldsUpdatedValueMap = new Map();
    this.customFieldsUpdatedValue = [];
    this.capacitiesUpdatedValue = [];
    this.hazardsUpdatedValue = [];
    this.specificationsUpdatedValue = [];
    this.maintenanceContractNumberUpdatedValue = null;
    this.maintenanceContractorUpdatedValue = null;
    this.maintenanceContractStartDateUpdatedValue = null;
    this.maintenanceContractTitleUpdatedValue = null;
    this.maintenanceContractEndDateUpdatedValue = null;
    this.referencesUpdatedValues = [];
    this.standardsUpdatedValues = [];

    this.resetDisableFlags();
  }

  public initializeAssemblyNomenclatureField(): void {
    this.assemblyNomenclatureUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeAssemblySectionNameField(): void {
    this.assemblySectionNameUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeAssemblyBarcodeField(): void {
    this.assemblyBarcodeUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeAssemblyPrimeComponentField(): void {
    this.assemblyPrimeComponentUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeAssemblyPmScheduleRequiredField(): void {
    this.assemblyPmScheduleRequiredUpdatedValue = false;
    this.refreshTypeSelections();
  }

  public initializeAssemblyPmPerformedWithPrimeComponentField(): void {
    this.assemblyPmPerformedWithPrimeComponentUpdatedValue = false;
    this.refreshTypeSelections();
  }

  public initializeAssemblyEngineeringRpeIdField(): void {
    this.assemblyEngineeringRpeIdUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeAssemblyRealPropertyEquipmentSpareField(): void {
    this.assemblyRealPropertyEquipmentSpareUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeAuditRiskFactorField(): void {
    this.auditRiskFactorFieldUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeAuditQaInspectionMethodField(): void {
    this.auditQaInspectionMethodUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeAuditQcInspectionMethodField(): void {
    this.auditQcInspectionMethodUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeAuditDataFields(): void {
    this.auditByUpdatedValue = null;
    this.auditDateUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeAuditDateField(): void {
    this.auditDateUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeInstallDateField(): void {
    this.installDateUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeLifeExpectancyField(): void {
    this.lifeExpectancyUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeConditionAssessmentRequiredField(): void {
    this.conditionAssessmentRequiredUpdatedValue = false;
    this.refreshTypeSelections();
  }

  public initializeConditionAssessmentOrganizationField(): void {
    this.conditionAssessmentOrganizationUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeConditionAssessmentPointOfContactField(): void {
    this.conditionAssessmentPointOfContactUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeConditionAssessmentConditionCodeField(): void {
    this.conditionAssessmentConditionCodeUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeConditionAssessmentConditionDateField(): void {
    this.conditionAssessmentConditionDateUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeConditionAssessmentRelatedCauseField(): void {
    this.conditionAssessmentRelatedCauseUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeConditionAssessmentField(): void {
    this.refreshTypeSelections();
  }

  public initializeAcquisitionCostField(): void {
    this.acquisitionCostUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeProductCatalogNumberField(): void {
    this.productCatalogNumberUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeProductManufacturerNameField(): void {
    this.productManufacturerNameUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeProductManufacturerSerialNumberField(): void {
    this.productManufacturerSerialNumberUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeProductModelNumberField(): void {
    this.productModelNumberUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeMaintenanceContractNumberField(): void {
    this.maintenanceContractNumberUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeMaintenanceContractTitleField(): void {
    this.maintenanceContractTitleUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeMaintenanceContractorField(): void {
    this.maintenanceContractorUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeMaintenanceContractStartDateField(): void {
    this.maintenanceContractStartDateUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeMaintenanceContractEndDateField(): void {
    this.maintenanceContractEndDateUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeEquipmentIdentifierField(): void {
    this.equipmentIdentifierUpdatedValue = null;
  }

  public initializeSpaceRooms(): void {
    this.spaceRoomsUpdatedValue = [new SpaceBulkUpdate({updateAction: 'ADD'})];
    this.spaceRoomsSelectedRoomSummaries = [];
    this.refreshSpaceRoomsList$.next(true);
    this.refreshTypeSelections();
  }

  public initializeSpaceZones(): void {
    this.spaceZonesUpdatedValue = [new ZonesBulkUpdate({updateAction: 'ADD'})];
    this.spaceZonesSelectedZones = [];
    this.refreshSpaceZonesList$.next(true);
    this.refreshTypeSelections();
  }

  public initializeWarrantyPurchaseOrderNumber(): void {
    this.warrantyPurchaseOrderNumberUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeWarrantyVendorContactNumber(): void {
    this.warrantyVendorRefUpdatedValue = null;
    this.warrantyContactUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeWarrantyStartDate(): void {
    this.warrantyStartDateUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeWarrantyLaborDuration(): void {
    this.warrantyLaborDurationUpdatedValue = null;
    this.warrantyLaborCalendarTypeUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeWarrantyPartsDuration(): void {
    this.warrantyPartsDurationUpdatedValue = null;
    this.warrantyPartsCalendarTypeUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public initializeCostInformationReplacementCost(): void {
    this.costInformationReplacementCostUpdatedValue = null;
    this.refreshTypeSelections();
  }

  public updateRecordStatus(save: boolean = true): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      isActive: this.getIsActiveValue(this.recordStatusUpdatedValue),
      save
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateRecordStatus((bulkUpdateRequest));
  }

  public updateRemoveRecords(save: boolean = true): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      save
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateRemoveRecords((bulkUpdateRequest));
  }

  public updateLocation(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      spaceRefId: (this.isRoomNumberFieldSelected && this.spaceRefIdUpdatedValue) ? this.spaceRefIdUpdatedValue : null,
      otherLocation: this.isOtherLocationFieldSelected ? this.otherLocationUpdatedValue : null,
      zoneId: (this.isZoneFieldSelected && this.zoneIdUpdatedValue) ? this.zoneIdUpdatedValue : null
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateLocation(bulkUpdateRequest);
  }

  public updateAssembly(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      barcode: this.isAssemblyBarcodeFieldSelected ? this.assemblyBarcodeUpdatedValue : null,
      rpssEngineeringId: this.isAssemblyEngineeringRpeId ? this.assemblyEngineeringRpeIdUpdatedValue : null,
      pmScheduleRequired: this.isAssemblyPmScheduleRequiredFieldSelected ? this.assemblyPmScheduleRequiredUpdatedValue : null,
      pmPerformedWithPrimeComponent: this.isAssemblyPmPerformedWithPrimeComponentFieldSelected ? this.assemblyPmPerformedWithPrimeComponentUpdatedValue : null,
      primeComponentId: this.isAssemblyPrimeComponentFieldSelected ? this.assemblyPrimeComponentUpdatedValue.id : null,
      realPropertyEquipmentSpare: this.isAssemblyRealPropertyEquipmentSpareFieldSelected
        ? this.assemblyRealPropertyEquipmentSpareUpdatedValue : null,
      sectionId: this.isAssemblySectionNameFieldSelected ? this.assemblySectionNameUpdatedValue.id : null
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateAssembly(bulkUpdateRequest);
  }

  public updateAdditional(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      qaInspectionMethod: this.isAuditQaInspectionMethodFieldSelected ? this.auditQaInspectionMethodUpdatedValue : null,
      qcInspectionMethod: this.isAuditQcInspectionMethodFieldSelected ? this.auditQcInspectionMethodUpdatedValue : null,
      riskFactor: this.isAuditRiskFactorFieldSelected ? this.auditRiskFactorFieldUpdatedValue : null
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateAdditional(bulkUpdateRequest);
  }

  public updateAudit(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      auditBy: this.isAuditByFieldSelected ? this.auditByUpdatedValue : null,
      auditDate: this.isAuditByFieldSelected ? this.auditDateUpdatedValue : null
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateAudit(bulkUpdateRequest);
  }

  public updateCapacities(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      capacityUpdates: this.isCapacitiesFieldSelected ? this.capacitiesUpdatedValue : null,
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateCapacities(bulkUpdateRequest);
  }

  public updateProductInformation(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      productCatalogNumber: this.isProductCatalogNumberFieldSelected ? this.productCatalogNumberUpdatedValue : null,
      productManufacturerNameId: this.isProductManufacturerNameFieldSelected ? this.productManufacturerNameUpdatedValue.id : null,
      productManufacturerSerialNumber: this.isProductManufacturerSerialNumberFieldSelected ? this.productManufacturerSerialNumberUpdatedValue : null,
      productModelNumber: this.isProductModelNumberFieldSelected ? this.productModelNumberUpdatedValue : null
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateProductInformation(bulkUpdateRequest);
  }

  public updateCostInformation(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      acquisitionCost: this.isAcquisitionCostFieldSelected ? this.acquisitionCostUpdatedValue : null,
      costInformationReplacementCost: this.isCostInformationReplacementCostFieldSelected ? this.costInformationReplacementCostUpdatedValue : null
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateCostInformation(bulkUpdateRequest);
  }

  public updateWarranty(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      warrantyPurchaseOrderNumber: this.isWarrantyPurchaseOrderNumberFieldSelected ? this.warrantyPurchaseOrderNumberUpdatedValue : null,
      warrantyVendorId: this.isWarrantyVendorContactFieldSelected ? this.warrantyVendorRefUpdatedValue.id : null,
      warrantyContact: this.isWarrantyVendorContactFieldSelected ? this.warrantyContactUpdatedValue.contactId : null,
      warrantyStartDate: this.isWarrantyStartDateFieldSelected ? this.warrantyStartDateUpdatedValue : null,
      warrantyLaborDuration: this.isWarrantyLaborDurationFieldSelected ? this.warrantyLaborDurationUpdatedValue : null,
      warrantyLaborCalendarType: this.isWarrantyLaborDurationFieldSelected ? this.warrantyLaborCalendarTypeUpdatedValue : null,
      warrantyPartsDuration: this.isWarrantyPartsDurationFieldSelected ? this.warrantyPartsDurationUpdatedValue : null,
      warrantyPartsCalendarType: this.isWarrantyPartsDurationFieldSelected ? this.warrantyPartsCalendarTypeUpdatedValue : null
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateWarrantyInformation(bulkUpdateRequest);
  }

  public updateMaintenanceContractInformation(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      maintenanceContractEndDate: this.isMaintenanceContractEndDateFieldSelected ? this.maintenanceContractEndDateUpdatedValue : null,
      maintenanceContractNumber: this.isMaintenanceContractNumberFieldSelected ? this.maintenanceContractNumberUpdatedValue : null,
      maintenanceContractStartDate: this.isMaintenanceContractStartDateFieldSelected ? this.maintenanceContractStartDateUpdatedValue : null,
      maintenanceContractTitle: this.isMaintenanceContractTitleFieldSelected ? this.maintenanceContractTitleUpdatedValue : null,
      maintenanceContractor: this.isMaintenanceContractorFieldSelected ? this.maintenanceContractorUpdatedValue : null,
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateMaintenanceContractInformation(bulkUpdateRequest);
  }

  public updateCustomFields(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      customFieldUpdates: this.customFieldsUpdatedValue
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateCustomFields(bulkUpdateRequest);
  }

  public updateConditionAssessment(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      assessingOrganization: this.isConditionAssessmentOrganizationFieldSelected ? this.conditionAssessmentOrganizationUpdatedValue : null,
      pointOfContact: this.isConditionAssessmentPointOfContactFieldSelected ? this.conditionAssessmentPointOfContactUpdatedValue : null,
      condition: this.isConditionAssessmentCodeFieldSelected ? this.conditionAssessmentConditionCodeUpdatedValue : null,
      conditionDeterminationDate: this.isConditionAssessmentConditionDateFieldSelected ? this.conditionAssessmentConditionDateUpdatedValue : null,
      relatedCause: this.isConditionAssessmentRelatedCauseFieldSelected ? this.conditionAssessmentRelatedCauseUpdatedValue : null,
      createdDate: new Date()
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateConditionAssessment(bulkUpdateRequest);
  }

  public updateConditionInformation(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      installDate: this.isInstallDateFieldSelected ? this.installDateUpdatedValue : null,
      lifeExpectancyInYears: this.isLifeExpectancyFieldSelected ? this.lifeExpectancyUpdatedValue : null,
      isAssessmentRequired: this.isConditionAssessmentRequiredFieldSelected ? this.conditionAssessmentRequiredUpdatedValue : null
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateConditionInformation(bulkUpdateRequest);
  }

  public updateSpaceRooms(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      spaceBulkUpdates: this.isSpaceRoomsFieldSelected ? this.spaceRoomsUpdatedValue : null,
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateSpaceRooms(bulkUpdateRequest);
  }

  public updateSpaceZones(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      zonesBulkUpdates: this.isSpaceZonesFieldSelected ? this.spaceZonesUpdatedValue : [],
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateSpaceZones(bulkUpdateRequest);
  }

  public updateSpecifications(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      specificationUpdates: this.isSpecificationsFieldSelected ? this.specificationsUpdatedValue : null,
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateSpecifications(bulkUpdateRequest);
  }

  public updateHazards(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      hazardUpdates: this.isHazardsFieldSelected ? this.hazardsUpdatedValue : null,
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateHazards(bulkUpdateRequest);
  }

  public updateReferences(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      referenceUpdates: this.isReferenceDocumentFieldSelected ? this.referencesUpdatedValues : [],
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateReferenceDocuments(bulkUpdateRequest);
  }

  public updateStandards(): Observable<Array<AssetManagementBulkUpdateResult>> {
    const request = {
      assetIds: this.selectedAssets.map(asset => asset.id),
      standardsUpdates: this.isStandardsFieldSelected ? this.standardsUpdatedValues : [],
    };
    const bulkUpdateRequest = new AssetManagementBulkUpdateRequest(request);
    return this.assetApiService.saveBulkUpdateStandards(bulkUpdateRequest);
  }

  private getIsActiveValue(recordStatusValue: string): boolean {
    return recordStatusValue === this.RECORD_STATUS_ACTIVE;
  }

  public gotoBulkUpdateResults(): void {
    this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORDS_BULK_UPDATE_RESULTS);
  }

  public getSelectedAssetIds(): Array<string> {
    return this.selectedAssets.map(asset => asset.id);
  }

  public getAssetsByAssetIds(ids: Array<string>): Observable<Array<Asset>> {
    return this.assetApiService.getAssetsByAssetIds(ids);
  }

  public getSelectedAssets(): Observable<Array<Asset>> {
    const selectedAssetIds = this.selectedAssets.map(asset => asset.id);
    return this.getAssetsByAssetIds(selectedAssetIds);
  }

  public getAllSameFacilityId(): string {
    const allSameFacility: boolean =  this.selectedAssets
      .map(asset => asset.locationInformation.facilityRef.id)
      .every((id, index, array) => id === array[0]);

    return (allSameFacility)
      ? this.selectedAssets[0].locationInformation.facilityRef.id
      : null;
  }

  public onSelectedChange(selected: boolean, record: AssetSearchResult): void {
    if (selected) {
      this.selectedAssets.push(record);
    }
    if (!selected) {
      this.selectedAssets = this.selectedAssets.filter(selectedAsset => selectedAsset.id !== record.id);
    }
  }

  public onSelectedEquipmentGroupChange(selected: boolean, record: AssetGroupSearchResults): void {
    if (selected) {
      this.selectedEquipmentGroups.push(record);
    }
    if (!selected) {
      this.selectedEquipmentGroups = this.selectedEquipmentGroups.filter(selectedGroup => selectedGroup.id !== record.id);
    }
  }

  public onSelectedManufacturerChange(selected: boolean, manufacturer: ManufacturerSearch): void {
    if (selected) {
      this.selectedManufacturers.push(manufacturer);
    }
    if (!selected) {
      this.selectedManufacturers = this.selectedManufacturers.filter(selectedManufacturer => selectedManufacturer.id !== manufacturer.id);
    }
  }

  public onSelectedNomenclatureChange(selected: boolean, nomenclature: NomenclatureSearch): void {
    if (selected) {
      this.selectedNomenclatures.push(nomenclature);
    }
    if (!selected) {
      this.selectedNomenclatures = this.selectedNomenclatures.filter(selectedNomenclature => selectedNomenclature.id !== nomenclature.id);
    }
  }

  public onSelectedMEChange(selected: boolean, record: MedicalEquipmentSearchResults): void {
    if (selected) {
      this.selectedMEs.push(record);
    }
    if (!selected) {
      this.selectedMEs = this.selectedMEs.filter(selectedME => selectedME.id !== record.id);
    }
  }

  public refreshTypeSelections(): void {
    this.resetDisableFlags();
    if (this.isRoomNumberFieldSelected || this.isOtherLocationFieldSelected || this.isZoneFieldSelected) {
      this.updateDisableFlags(this.LOCATION_TYPE);
    } else if (this.isAssemblyBarcodeFieldSelected || this.isAssemblyEngineeringRpeId
      || this.isAssemblyPrimeComponentFieldSelected
      || this.isAssemblyRealPropertyEquipmentSpareFieldSelected || this.isAssemblySectionNameFieldSelected) {
      this.updateDisableFlags(this.ASSEMBLY_TYPE);
    } else if (this.isAuditRiskFactorFieldSelected || this.isAuditQaInspectionMethodFieldSelected
      || this.isAuditQcInspectionMethodFieldSelected) {
      this.updateDisableFlags(this.ADDITIONAL_TYPE);
    } else if (this.isAuditByFieldSelected || this.isAuditDateFieldSelected) {
      this.updateDisableFlags(this.AUDIT_TYPE);
    } else if (this.isProductCatalogNumberFieldSelected || this.isProductManufacturerNameFieldSelected
      || this.isProductManufacturerSerialNumberFieldSelected || this.isProductModelNumberFieldSelected) {
      this.updateDisableFlags(this.PRODUCT_INFORMATION_TYPE);
    } else if (this.isAcquisitionCostFieldSelected || this.isCostInformationReplacementCostFieldSelected) {
      this.updateDisableFlags(this.COST_INFORMATION_TYPE);
    } else if (this.isMaintenanceContractEndDateFieldSelected || this.isMaintenanceContractNumberFieldSelected
      || this.isMaintenanceContractorFieldSelected || this.isMaintenanceContractStartDateFieldSelected
      || this.isMaintenanceContractTitleFieldSelected) {
     this.updateDisableFlags(this.MAINTENANCE_CONTRACT_INFORMATION_TYPE);
    } else if (!this.utilService.isArrayNullOrEmpty(this.customFieldsUpdatedValue)) {
      this.updateDisableFlags(this.CUSTOM_FIELDS_TYPE);
    } else if (this.isConditionAssessmentOrganizationFieldSelected
      || this.isConditionAssessmentCodeFieldSelected
      || this.isConditionAssessmentConditionDateFieldSelected
      || this.isConditionAssessmentRelatedCauseFieldSelected) {
      this.updateDisableFlags(this.CONDITION_ASSESSMENT_TYPE);
    } else if (this.isConditionAssessmentRequiredFieldSelected || this.isInstallDateFieldSelected || this.isLifeExpectancyFieldSelected) {
      this.updateDisableFlags(this.CONDITION_INFORMATION_TYPE);
    } else if (this.isSpaceRoomsFieldSelected) {
      this.updateDisableFlags(this.SPACE_ROOMS_TYPE);
    } else if (this.isSpecificationsFieldSelected) {
      this.updateDisableFlags(this.SPECIFICATIONS_TYPE);
    } else if (this.isCapacitiesFieldSelected) {
      this.updateDisableFlags(this.CAPACITIES_TYPE);
    } else if (this.isHazardsFieldSelected) {
      this.updateDisableFlags(this.HAZARDS_TYPE);
    } else if (this.isWarrantyLaborDurationFieldSelected
      || this.isWarrantyPartsDurationFieldSelected || this.isWarrantyPurchaseOrderNumberFieldSelected
      || this.isWarrantyVendorContactFieldSelected || this.isWarrantyStartDateFieldSelected) {
      this.updateDisableFlags(this.WARRANTY_INFORMATION_TYPE);
    } else if (this.isReferenceDocumentFieldSelected) {
      this.updateDisableFlags(this.REFERENCE_DOCUMENT_TYPE);
    } else if (this.isStandardsFieldSelected) {
      this.updateDisableFlags(this.STANDARDS_TYPE);
    } else if (this.isSpaceZonesFieldSelected) {
      this.updateDisableFlags(this.SPACE_ZONES_TYPE);
    }
  }

  public updateDisableFlags(selectedType: string) {
    this.disableLocationType = (selectedType !== this.LOCATION_TYPE);
    this.disableAssemblyType = (selectedType !== this.ASSEMBLY_TYPE);
    this.disableAdditionalType = (selectedType !== this.ADDITIONAL_TYPE);
    this.disableAuditType = (selectedType !== this.AUDIT_TYPE);
    this.disableCapacitiesType = (selectedType !== this.CAPACITIES_TYPE);
    this.disableConditionAssessmentType = (selectedType !== this.CONDITION_ASSESSMENT_TYPE);
    this.disableConditionInformationType = (selectedType !== this.CONDITION_INFORMATION_TYPE);
    this.disableCostInformationType = (selectedType !== this.COST_INFORMATION_TYPE);
    this.disableCustomFieldsType = (selectedType !== this.CUSTOM_FIELDS_TYPE);
    this.disableHazardsType = (selectedType !== this.HAZARDS_TYPE);
    this.disableMaintenanceContractType = (selectedType !== this.MAINTENANCE_CONTRACT_INFORMATION_TYPE);
    this.disableProductInformationType = (selectedType !== this.PRODUCT_INFORMATION_TYPE);
    this.disableSpaceRoomsType = (selectedType !== this.SPACE_ROOMS_TYPE);
    this.disableSpecificationsType = (selectedType !== this.SPECIFICATIONS_TYPE);
    this.disableWarrantyInfoType = (selectedType !== this.WARRANTY_INFORMATION_TYPE);
    this.disableReferenceType = (selectedType !== this.REFERENCE_DOCUMENT_TYPE);
    this.disableStandardsType = (selectedType !== this.STANDARDS_TYPE);
    this.disableSpaceZonesType = (selectedType !== this.SPACE_ZONES_TYPE);
  }

  private resetDisableFlags(): void {
    this.disableAssemblyType = false;
    this.disableAdditionalType = false;
    this.disableAuditType = false;
    this.disableCapacitiesType = false;
    this.disableConditionAssessmentType = false;
    this.disableConditionInformationType = false;
    this.disableCostInformationType = false;
    this.disableCustomFieldsType = false;
    this.disableHazardsType = false;
    this.disableLocationType = false;
    this.disableMaintenanceContractType = false;
    this.disableProductInformationType = false;
    this.disableSpaceRoomsType = false;
    this.disableSpecificationsType = false;
    this.disableWarrantyInfoType = false;
    this.disableReferenceType = false;
    this.disableStandardsType = false;
    this.disableSpaceZonesType = false;
  }

}
