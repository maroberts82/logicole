import {FacilityTypeRef} from './facility-type-ref.model';
import {ConditionCodeRef} from './condition-code-ref.model';
import {ConstructionTypeRef} from './construction-type-ref.model';
import {RpaTypeRef} from './rpa-type-ref.model';
import {RpaInterestTypeRef} from './rpa-interest-type-ref.model';
import {RpaOperationalStatusRef} from './rpa-operational-status-ref.model';
import {CommandClaimantRef} from './command-claimant-ref.model';
import {FunctionalCapabilityRef} from './functional-capability-ref.model';
import {HistoricStatusRef} from './historic-status-ref.model';
import {ConstructionMaterialRef} from './construction-material-ref.model';
import {RpaSustainabilityRef} from './rpa-sustainability-ref.model';
import {AdaComplianceRef} from './ada-compliance-ref.model';
import {OrganizationCodeRef} from './organization-code-ref.model';
import {MainAccountCodeRef} from './main-account-code-ref.model';
import {RealPropertyAddress} from './real-property-address.model';
import {RecordTypeRef} from './record-type-ref.model';
import {CategoryCode} from './category-code.model';
import {GeoLocation} from './geo-location.model';
import {Attachment, Note, OrganizationRef} from '@lc-app-models';
import {SiteRef} from './site-ref.model';
import {FacilityBusinessContact} from './facility-business-contact.model';
import {CategoryCodeRef} from './category-code-ref.model';
import {FacilityAttributeRef} from './facility-attribute-ref.model';


export class Facility {
  public id: string = '';
  public siteRef: SiteRef;
  public facilityNumber: string = '';
  public name: string = '';
  public facilityTypeRef: FacilityTypeRef;
  public isPrimaryFacility: boolean = false;
  public yearBuilt: Date;
  public siteDodaac: string = '';
  public dmlssFacilitySerial: number = 0;
  public conditionCodeRef: ConditionCodeRef;
  public categoryCodeId: string = '';
  public constructionTypeRef: ConstructionTypeRef;
  public facilityRpuid: string = '';
  public propertyRecord: string = '';
  public originalCost: number = 0;
  public plantReplacementValue: number = 0;
  public rpaTypeRef: RpaTypeRef;
  public rpaInterestTypeRef: RpaInterestTypeRef;
  public rpaOperationalStatusRef: RpaOperationalStatusRef;
  public rpaUtilizationRate: number = 0.0;
  public rpaCommandClaimantRef: CommandClaimantRef;
  public rpaCurrentUseFunctionRef: FunctionalCapabilityRef;
  public rpaPlacedInServiceDate: Date;
  public floorsAboveGroundQty: number = 0;
  public floorsBelowGroundQty: number = 0;
  public rpaNeigborhoodName: string = '';
  public rpaDescription: string = '';
  public rpaDesignCategoryId: string = '';
  public rpaHistoricStatusRef: HistoricStatusRef;
  public rpaHistoricStatusDate: Date;

  public rpaConstructMaterialRef: ConstructionMaterialRef;
  public estimatedUsefulQty: number = 0;
  public acquisitionDate: Date;
  public rpaSustainabilityRef: RpaSustainabilityRef;
  public adaComplianceRef: AdaComplianceRef;
  public isHandicappedAccessible: boolean = false;
  public hasCipPhase: boolean = false;

  public financialReportingOrgRef: OrganizationCodeRef;
  public acquisitionFundingOrgRef: OrganizationCodeRef;
  public replacementFundingOrgRef: OrganizationCodeRef;
  public modernFundingOrgRef: OrganizationCodeRef;
  public annualOperatingCost: number = 0.0;
  public acquisitionFundRef: MainAccountCodeRef;
  public replacementFundRef: MainAccountCodeRef;
  public modernizationFundRef: MainAccountCodeRef;
  public isFacilityActive: boolean = false;
  public isFacilityActiveFormatted: string = '';

  public facilityAddress: RealPropertyAddress;
  public currentDepreciation: number = 0.0;
  public totalDepreciation: number = 0.0;
  public isIncludedInMajorRangeTest: boolean = false;
  public acquisitionBasicCost: number = 0.0;
  public acquisitionCost: number = 0.0;
  public acquisitionRecordedCost: number = 0.0;

  public lastAuditBy: string;
  public lastAuditDate: string;

  public recordTypeRef: RecordTypeRef;

  public isEquivalencyRequired: boolean = false;
  public equivalencyDate: string;
  public isStatementConditionRequired: boolean = false;
  public statementConditionReqDate: string;
  public jointCommissionId: string;

  public geoLocation: GeoLocation;

  public attachments: Attachment[] = [];
  public notes: Note[] = [];

  public retrievedCategoryCode: CategoryCode;
  public retrievedRpaDesignCategoryCode: CategoryCode;
  public managedByNodeRef: OrganizationRef;

  public businessContacts: FacilityBusinessContact[] = [];
  public categoryCodeRef: CategoryCodeRef;
  public facilityAttributeList: FacilityAttributeRef[] = [];

  constructor(obj?: Facility) {
    this.id = obj && obj.id || '';
    this.siteRef = obj && obj.siteRef || new SiteRef();
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.name = obj && obj.name || '';
    this.facilityTypeRef = obj && obj.facilityTypeRef || new FacilityTypeRef();
    this.isPrimaryFacility = obj && obj.isPrimaryFacility || false;
    this.yearBuilt = obj && obj.yearBuilt || new Date();
    this.siteDodaac = obj && obj.siteDodaac || '';
    this.dmlssFacilitySerial = obj && obj.dmlssFacilitySerial || 0;
    this.conditionCodeRef = obj && obj.conditionCodeRef || new ConditionCodeRef();
    this.categoryCodeId = obj && obj.categoryCodeId || '';
    this.constructionTypeRef = obj && obj.constructionTypeRef || new ConstructionTypeRef();
    this.facilityRpuid = obj && obj.facilityRpuid || '';
    this.propertyRecord = obj && obj.propertyRecord || '';
    this.originalCost = obj && obj.originalCost || 0;
    this.plantReplacementValue = obj && obj.plantReplacementValue || 0;
    this.rpaTypeRef = obj && obj.rpaTypeRef || new RpaTypeRef();
    this.rpaInterestTypeRef = obj && obj.rpaInterestTypeRef || new RpaInterestTypeRef();
    this.rpaOperationalStatusRef = obj && obj.rpaOperationalStatusRef || new RpaOperationalStatusRef();
    this.rpaUtilizationRate = obj && obj.rpaUtilizationRate || 0.0;
    this.rpaCommandClaimantRef = obj && obj.rpaCommandClaimantRef || new CommandClaimantRef();
    this.rpaCurrentUseFunctionRef = obj && obj.rpaCurrentUseFunctionRef || new FunctionalCapabilityRef();
    this.rpaPlacedInServiceDate = obj && obj.rpaPlacedInServiceDate || null;
    this.floorsAboveGroundQty = obj && obj.floorsAboveGroundQty || 0;
    this.floorsBelowGroundQty = obj && obj.floorsBelowGroundQty || 0;
    this.rpaNeigborhoodName = obj && obj.rpaNeigborhoodName || '';
    this.rpaDescription = obj && obj.rpaDescription || '';
    this.rpaDesignCategoryId = obj && obj.rpaDesignCategoryId || '';
    this.rpaHistoricStatusRef = obj && obj.rpaHistoricStatusRef || new HistoricStatusRef();
    this.rpaHistoricStatusDate = obj && obj.rpaHistoricStatusDate || null;

    this.rpaConstructMaterialRef = obj && obj.rpaConstructMaterialRef || new ConstructionMaterialRef();
    this.estimatedUsefulQty = obj && obj.estimatedUsefulQty || 0;
    this.acquisitionDate = obj && obj.acquisitionDate || null;
    this.rpaSustainabilityRef = obj && obj.rpaSustainabilityRef || new RpaSustainabilityRef();
    this.adaComplianceRef = obj && obj.adaComplianceRef || new AdaComplianceRef();
    this.isHandicappedAccessible = obj && obj.isHandicappedAccessible || false;
    this.hasCipPhase = obj && obj.hasCipPhase || false;

    this.financialReportingOrgRef = obj && obj.financialReportingOrgRef || new OrganizationCodeRef();
    this.acquisitionFundingOrgRef = obj && obj.acquisitionFundingOrgRef || new OrganizationCodeRef();
    this.replacementFundingOrgRef = obj && obj.replacementFundingOrgRef || new OrganizationCodeRef();
    this.modernFundingOrgRef = obj && obj.modernFundingOrgRef || new OrganizationCodeRef();
    this.annualOperatingCost = obj && obj.annualOperatingCost || 0.0;
    this.acquisitionFundRef = obj && obj.acquisitionFundRef || new MainAccountCodeRef();
    this.replacementFundRef = obj && obj.replacementFundRef || new MainAccountCodeRef();
    this.modernizationFundRef = obj && obj.modernizationFundRef || new MainAccountCodeRef();
    this.isFacilityActive = obj && obj.isFacilityActive || false;

    this.facilityAddress = obj && obj.facilityAddress || new RealPropertyAddress();
    this.currentDepreciation = obj && obj.currentDepreciation || 0.0;
    this.totalDepreciation = obj && obj.totalDepreciation || 0.0;
    this.isIncludedInMajorRangeTest = obj && obj.isIncludedInMajorRangeTest || false;
    this.acquisitionBasicCost = obj && obj.acquisitionBasicCost || 0.0;
    this.acquisitionCost = obj && obj.acquisitionCost || 0.0;
    this.acquisitionRecordedCost = obj && obj.acquisitionRecordedCost || 0.0;

    this.lastAuditBy = obj && obj.lastAuditBy || '';
    this.lastAuditDate = obj && obj.lastAuditDate || null;

    this.recordTypeRef = obj && obj.recordTypeRef || new RecordTypeRef();

    this.isEquivalencyRequired = obj && obj.isEquivalencyRequired || false;
    this.equivalencyDate = obj && obj.equivalencyDate || '';
    this.isStatementConditionRequired = obj && obj.isStatementConditionRequired || false;
    this.statementConditionReqDate = obj && obj.statementConditionReqDate || '';
    this.jointCommissionId = obj && obj.jointCommissionId || '';

    if (obj && obj.attachments) {
      this.attachments = [];
      for (let i = 0; i < obj.attachments.length; i++) {
        this.attachments.push(obj.attachments[i]);
      }
    } else {
      this.attachments = [];
    }

    if (obj && obj.notes) {
      this.notes = [];
      for (let i = 0; i < obj.notes.length; i++) {
        this.notes.push(obj.notes[i]);
      }
    } else {
      this.notes = [];
    }

    this.retrievedCategoryCode = obj && obj.retrievedCategoryCode || new CategoryCode();
    this.retrievedRpaDesignCategoryCode = obj && obj.retrievedRpaDesignCategoryCode || new CategoryCode();
    this.geoLocation = obj && obj.geoLocation || new GeoLocation();

    if (obj && obj.businessContacts) {
      this.businessContacts = [];
      for (let i = 0; i < obj.businessContacts.length; i++) {
        this.businessContacts.push(obj.businessContacts[i]);
      }
    } else {
      this.businessContacts = [];
    }

    this.managedByNodeRef = obj && obj.managedByNodeRef || new OrganizationRef();
    this.categoryCodeRef = obj && obj.categoryCodeRef || new CategoryCodeRef();

    if (obj && obj.facilityAttributeList) {
      this.facilityAttributeList = [];
      for (let i = 0; i < obj.facilityAttributeList.length; i++) {
        this.facilityAttributeList.push(obj.facilityAttributeList[i]);
      }
    } else {
      this.facilityAttributeList = [];
    }
  }
}
