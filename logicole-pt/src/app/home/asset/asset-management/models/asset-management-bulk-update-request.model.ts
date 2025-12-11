import {AssetManagementBulkUpdateField} from './asset-management-bulk-update-field.model';
import {AssetLocationInformation} from './asset-location-information.model';
import {HazardsBulkUpdate} from './hazards-bulk-update.model';
import {SpecificationsBulkUpdate} from './specifications-bulk-update.model';
import {CustomFieldValue} from '../../../../models/custom-field-value.model';
import {CapacitiesBulkUpdate} from './capacities-bulk-update.model';
import {ReferenceBulkUpdate} from './reference-bulk-update.model';
import {StandardsBulkUpdate} from './standards-bulk-update.model';
import {SpaceRef} from '../../../real-property/space/models/space-ref.model';
import {ZoneRef} from '../../../real-property/space/models/zone-ref.model';
import {SpaceBulkUpdate} from './space-bulk-update';
import {ZonesBulkUpdate} from './zones-bulk-update';

export class AssetManagementBulkUpdateRequest {
  public assetIds: Array<string>;
  public isActive: boolean;

  public locationInformation: AssetLocationInformation;
  public spaceRefId: string;
  public otherLocation: string;
  public zoneId: string;
  public nomenclatureId: string;
  public realPropertyEquipmentSpare: string;
  public sectionId: string;
  public barcode: string;
  public primeComponentId: string;
  public pmPerformedWithPrimeComponent: boolean;
  public pmScheduleRequired: boolean;
  public rpssEngineeringId: string;
  public riskFactor: string;
  public qaInspectionMethod: string;
  public qcInspectionMethod: string;
  public auditBy: string;
  public auditDate: Date;
  public installDate: Date;
  public lifeExpectancyInYears: string;
  public isAssessmentRequired: boolean;
  public assessingOrganization: string;
  public pointOfContact: string;
  public condition: string;
  public conditionDeterminationDate: Date;
  public relatedCause: string;
  public customFieldUpdates: Array<CustomFieldValue>;
  public capacityUpdates: Array<CapacitiesBulkUpdate>;
  public specificationUpdates: Array<SpecificationsBulkUpdate>;
  public hazardUpdates: Array<HazardsBulkUpdate>;
  public acquisitionCost: number;
  public productCatalogNumber: string;
  public productManufacturerNameId: string;
  public productManufacturerSerialNumber: string;
  public productModelNumber: string;
  public maintenanceContractNumber: string;
  public maintenanceContractor: string;
  public maintenanceContractEndDate: Date;
  public maintenanceContractStartDate: Date;
  public maintenanceContractTitle: string;
  public equipmentIdentifier: string;
  public warrantyPurchaseOrderNumber: string;
  public warrantyVendorId: string;
  public warrantyContact: string;
  public warrantyStartDate: Date;
  public warrantyLaborDuration: number;
  public warrantyLaborCalendarType: string;
  public warrantyLaborEndDate: Date;
  public warrantyPartsDuration: number;
  public warrantyPartsCalendarType: string;
  public warrantyPartsEndDate: Date;
  public costInformationReplacementCost: number;
  public fields:  Array<AssetManagementBulkUpdateField>;
  public referenceUpdates: Array<ReferenceBulkUpdate>;
  public standardsUpdates: Array<StandardsBulkUpdate>;
  public spaceBulkUpdates: Array<SpaceBulkUpdate>;
  public zonesBulkUpdates: Array<ZonesBulkUpdate>;

  constructor(obj?: any) {
    this.assetIds = obj && obj.assetIds || [];
    this.isActive = (obj && obj.hasOwnProperty('isActive')) ? obj.isActive : true;
    this.fields = (obj && obj.hasOwnProperty('fields'))
      ? obj.fields.map(field => new AssetManagementBulkUpdateField(field)) : [];

    this.locationInformation = (obj && obj.hasOwnProperty('locationInformation')) ? obj.locationInformation : new AssetLocationInformation();
    this.spaceRefId = (obj && obj.hasOwnProperty('spaceRefId')) ? obj.spaceRefId : null;
    this.otherLocation = (obj && obj.hasOwnProperty('otherLocation')) ? obj.otherLocation : null;
    this.zoneId = (obj && obj.hasOwnProperty('zoneId')) ? obj.zoneId : null;
    this.nomenclatureId = (obj && obj.hasOwnProperty('nomenclatureId')) ? obj.nomenclatureId : null;
    this.realPropertyEquipmentSpare = (obj && obj.hasOwnProperty('realPropertyEquipmentSpare')) ? obj.realPropertyEquipmentSpare : null;
    this.sectionId = (obj && obj.hasOwnProperty('sectionId')) ? obj.sectionId : null;
    this.primeComponentId = (obj && obj.hasOwnProperty('primeComponentId')) ? obj.primeComponentId : null;
    this.pmPerformedWithPrimeComponent = (obj && obj.hasOwnProperty('pmPerformedWithPrimeComponent')) ? obj.pmPerformedWithPrimeComponent : null;
    this.pmScheduleRequired = (obj && obj.hasOwnProperty('pmScheduleRequired')) ? obj.pmScheduleRequired : null;
    this.barcode = (obj && obj.hasOwnProperty('barcode')) ? obj.barcode : null;
    this.rpssEngineeringId = (obj && obj.hasOwnProperty('rpssEngineeringId')) ? obj.rpssEngineeringId : null;
    this.riskFactor = (obj && obj.hasOwnProperty('riskFactor')) ? obj.riskFactor : null;
    this.qaInspectionMethod = (obj && obj.hasOwnProperty('qaInspectionMethod')) ? obj.qaInspectionMethod : null;
    this.qcInspectionMethod = (obj && obj.hasOwnProperty('qcInspectionMethod')) ? obj.qcInspectionMethod : null;
    this.auditBy = (obj && obj.hasOwnProperty('auditBy')) ? obj.auditBy : null;
    this.auditDate = (obj && obj.hasOwnProperty('auditDate')) ? obj.auditDate : null;
    this.installDate = (obj && obj.hasOwnProperty('installDate')) ? obj.installDate : null;
    this.lifeExpectancyInYears = (obj && obj.hasOwnProperty('lifeExpectancyInYears')) ? obj.lifeExpectancyInYears : null;
    this.isAssessmentRequired = (obj && obj.hasOwnProperty('isAssessmentRequired')) ? obj.isAssessmentRequired : null;
    this.assessingOrganization = (obj && obj.hasOwnProperty('assessingOrganization')) ? obj.assessingOrganization : null;
    this.pointOfContact = (obj && obj.hasOwnProperty('pointOfContact')) ? obj.pointOfContact : null;
    this.condition = (obj && obj.hasOwnProperty('condition')) ? obj.condition : null;
    this.conditionDeterminationDate = (obj && obj.hasOwnProperty('conditionDeterminationDate')) ? obj.conditionDeterminationDate : null;
    this.relatedCause = (obj && obj.hasOwnProperty('relatedCause')) ? obj.relatedCause : null;
    this.hazardUpdates = (obj && obj.hasOwnProperty('hazardUpdates'))
      ? obj.hazardUpdates.map(hazardUpdate => new HazardsBulkUpdate(hazardUpdate)) : [];
    this.customFieldUpdates = (obj && obj.hasOwnProperty('customFieldUpdates'))
      ? obj.customFieldUpdates.map(customFieldUpdates => new CustomFieldValue(customFieldUpdates)) : [];
    this.capacityUpdates = (obj && obj.hasOwnProperty('capacityUpdates'))
      ? obj.capacityUpdates.map(capacityUpdate => new CapacitiesBulkUpdate(capacityUpdate)) : [];
    this.specificationUpdates = (obj && obj.hasOwnProperty('specificationUpdates'))
      ? obj.specificationUpdates.map(specificationUpdate => new SpecificationsBulkUpdate(specificationUpdate)) : [];
    this.acquisitionCost = (obj && obj.hasOwnProperty('acquisitionCost')) ? obj.acquisitionCost : null;
    this.productCatalogNumber = (obj && obj.hasOwnProperty('productCatalogNumber')) ? obj.productCatalogNumber : null;
    this.productManufacturerNameId = (obj && obj.hasOwnProperty('productManufacturerNameId')) ? obj.productManufacturerNameId : null;
    this.productManufacturerSerialNumber = (obj && obj.hasOwnProperty('productManufacturerSerialNumber'))
      ? obj.productManufacturerSerialNumber : null;
    this.productModelNumber = (obj && obj.hasOwnProperty('productModelNumber')) ? obj.productModelNumber : null;
    this.maintenanceContractNumber = (obj && obj.hasOwnProperty('maintenanceContractNumber')) ? obj.maintenanceContractNumber : null;
    this.maintenanceContractor = (obj && obj.hasOwnProperty('maintenanceContractor')) ? obj.maintenanceContractor : null;
    this.maintenanceContractStartDate = (obj && obj.hasOwnProperty('maintenanceContractStartDate')) ? obj.maintenanceContractStartDate : null;
    this.maintenanceContractTitle = (obj && obj.hasOwnProperty('maintenanceContractTitle')) ? obj.maintenanceContractTitle : null;
    this.maintenanceContractEndDate = (obj && obj.hasOwnProperty('maintenanceContractEndDate')) ? obj.maintenanceContractEndDate : null;
    this.equipmentIdentifier = (obj && obj.hasOwnProperty('equipmentIdentifier')) ? obj.equipmentIdentifier : null;
    this.warrantyPurchaseOrderNumber = (obj && obj.hasOwnProperty('warrantyPurchaseOrderNumber')) ? obj.warrantyPurchaseOrderNumber : null;
    this.warrantyVendorId = (obj && obj.hasOwnProperty('warrantyVendorId')) ? obj.warrantyVendorId : null;
    this.warrantyContact = (obj && obj.hasOwnProperty('warrantyContact')) ? obj.warrantyContact : null;
    this.warrantyStartDate = (obj && obj.hasOwnProperty('warrantyStartDate')) ? obj.warrantyStartDate : null;
    this.warrantyLaborDuration = (obj && obj.hasOwnProperty('warrantyLaborDuration')) ? obj.warrantyLaborDuration : null;
    this.warrantyLaborCalendarType = (obj && obj.hasOwnProperty('warrantyLaborCalendarType')) ? obj.warrantyLaborCalendarType : null;
    this.warrantyLaborEndDate = (obj && obj.hasOwnProperty('warrantyLaborEndDate')) ? obj.warrantyLaborEndDate : null;
    this.warrantyPartsDuration = (obj && obj.hasOwnProperty('warrantyPartsDuration')) ? obj.warrantyPartsDuration : null;
    this.warrantyPartsCalendarType = (obj && obj.hasOwnProperty('warrantyPartsCalendarType')) ? obj.warrantyPartsCalendarType : null;
    this.warrantyPartsEndDate = (obj && obj.hasOwnProperty('warrantyPartsEndDate')) ? obj.warrantyPartsEndDate : null;
    this.costInformationReplacementCost = (obj && obj.hasOwnProperty('costInformationReplacementCost'))
      ? obj.costInformationReplacementCost : null;
    this.referenceUpdates = (obj && obj.hasOwnProperty('referenceUpdates'))
      ? obj.referenceUpdates : [];
    this.standardsUpdates = (obj && obj.hasOwnProperty('standardsUpdates'))
      ? obj.standardsUpdates : [];
    this.spaceBulkUpdates = (obj && obj.hasOwnProperty('spaceBulkUpdates'))
      ? obj.spaceBulkUpdates : null;
    this.zonesBulkUpdates = (obj && obj.hasOwnProperty('zonesBulkUpdates'))
      ? obj.zonesBulkUpdates : null;
  }
}
