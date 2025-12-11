import {FacilityRef} from './facility-ref.model';
import {MainAccountCodeRef} from './main-account-code-ref.model';
import {GrantCapitalLeaseCriteriaRef} from './grant-capital-lease-criteria-ref.model';
import {GrantAuthorityTypeRef} from './grant-authority-type-ref.model';
import {FacilityLeaseCost} from './facility-lease-cost.model';
import {InstrumentTypeRef} from './instrument-type-ref.model';
import {InstrumentAmendment} from './instrument-amendment.model';
import {OrganizationCodeRef} from './organization-code-ref.model';
import {GrantStatusRef} from './grant-status-ref.model';

export class FacilityGrant {
  public id: string = '';
  public actualTerminationDate: Date;
  public annualCostAmt: number;
  public authorityTypeRef: GrantAuthorityTypeRef;
  public capitalLeaseCriteriaRef: GrantCapitalLeaseCriteriaRef;
  public cancellationNotificationTx: string = '';
  public endDate: Date;
  public facilityRef: FacilityRef;
  public grantExecutionAgent: string = '';
  public granteeOrganization: OrganizationCodeRef;
  public grantorOrganization: OrganizationCodeRef;
  public grantorDistrict: string = '';
  public grantorFirm: string = '';
  public grantorOption: string = '';
  public improvementAllowInd: boolean;
  public instrumentAmendmentList: InstrumentAmendment[];
  public instrumentNumber: string = '';
  public instrumentTypeCodeRef: InstrumentTypeRef;
  public isGranteeMaintained: boolean;
  public isParkingIncluded: boolean;
  public isTenantImprovementAllowanceIncluded: boolean;
  public leaseCosts: FacilityLeaseCost[];
  public maintenanceInd: boolean;
  public parkingInd: boolean;
  public programFundCode: MainAccountCodeRef;
  public startDate: Date;
  public status: GrantStatusRef;


  constructor(obj?: FacilityGrant) {
    this.id = obj && obj.id || '';
    this.actualTerminationDate = obj && obj.actualTerminationDate || null;
    this.annualCostAmt = obj && obj.annualCostAmt;
    if (obj && obj.authorityTypeRef) {
      this.authorityTypeRef = new GrantAuthorityTypeRef(obj.authorityTypeRef);
    } else {
      this.authorityTypeRef = null;
    }
    if (obj && obj.capitalLeaseCriteriaRef) {
      this.capitalLeaseCriteriaRef = new GrantCapitalLeaseCriteriaRef(obj.capitalLeaseCriteriaRef);
    } else {
      this.capitalLeaseCriteriaRef = null;
    }
    this.cancellationNotificationTx = obj && obj.cancellationNotificationTx;
    this.endDate = obj && obj.endDate || null;
    if (obj && obj.facilityRef) {
      this.facilityRef = new FacilityRef(obj.facilityRef);
    } else {
      this.facilityRef = new FacilityRef();
    }
    this.grantExecutionAgent = obj && obj.grantExecutionAgent || '';
    if (obj && obj.granteeOrganization) {
      this.granteeOrganization = new OrganizationCodeRef(obj.granteeOrganization);
    } else {
      this.granteeOrganization = null;
    }
    if (obj && obj.grantorOrganization) {
      this.grantorOrganization = new OrganizationCodeRef(obj.grantorOrganization);
    } else {
      this.grantorOrganization = null;
    }
    this.grantorDistrict = obj && obj.grantorDistrict || '';
    this.grantorFirm = obj && obj.grantorFirm || '';
    this.grantorOption = obj && obj.grantorOption || '';
    this.improvementAllowInd = obj && obj.improvementAllowInd;
    this.instrumentAmendmentList = obj && obj.instrumentAmendmentList || [];
    this.instrumentNumber = obj && obj.instrumentNumber || '';
    if (obj && obj.instrumentTypeCodeRef) {
      this.instrumentTypeCodeRef = new InstrumentTypeRef(obj.instrumentTypeCodeRef);
    } else {
      this.instrumentTypeCodeRef = null;
    }
    this.isGranteeMaintained = obj && obj.isGranteeMaintained;
    this.isParkingIncluded = obj && obj.isParkingIncluded;
    this.isTenantImprovementAllowanceIncluded = obj && obj.isTenantImprovementAllowanceIncluded;
    this.leaseCosts = obj && obj.leaseCosts || [];
    this.maintenanceInd = obj && obj.maintenanceInd;
    this.parkingInd = obj && obj.parkingInd;
    if (obj && obj.programFundCode) {
      this.programFundCode = new MainAccountCodeRef(obj.programFundCode);
    } else {
      this.programFundCode = null;
    }
    this.startDate = obj && obj.startDate || null;
    if (obj && obj.status) {
      this.status = new GrantStatusRef(obj.status);
    } else {
      this.status = null;
    }
  }
}
