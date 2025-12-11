import {Metadata} from '../../../models/metadata.model';

export class RpimGrant {
  public installationName: string;
  public realPropertySiteUniqueIdentifier: string;
  public siteName: string;
  public realPropertyUniqueIdentifier: string;
  public facilityNumber: string;
  public grantActualTerminationDate: string;
  public grantAnnualCostAmount: string;
  public grantAuthorityTypeCode: string;
  public grantAuthorityTypeDescription: string;
  public grantBaseAnnualDollarAmount: string;
  public grantCancellationNotificationPeriodQuantity: string;
  public grantCapitalLeaseCriteriaCode: string;
  public grantCapitalLeaseCriteriaDescription: string;
  public grantEndDate: string;
  public grantMaintenanceIndicator: string;
  public grantParkingIndicator: string;
  public grantProgramFundCode: string;
  public grantStartDate: string;
  public grantStatusCode: string;
  public grantStatusName: string;
  public grantTenantImprovementAllowanceIndicator: string;
  public grantTermPeriodQuantity: string;
  public granteeOrganizationCode: string;
  public granteeOrganizationName: string;
  public grantorOrganizationCode: string;
  public grantorOrganizationName: string;
  public _metadata: Metadata;

  constructor(obj?: RpimGrant) {
    this.installationName = obj && obj.installationName;
    this.realPropertySiteUniqueIdentifier = obj && obj.realPropertySiteUniqueIdentifier;
    this.siteName = obj && obj.siteName;
    this.realPropertyUniqueIdentifier = obj && obj.realPropertyUniqueIdentifier;
    this.facilityNumber = obj && obj.facilityNumber;
    this.grantActualTerminationDate = obj && obj.grantActualTerminationDate;
    this.grantAnnualCostAmount = obj && obj.grantAnnualCostAmount;
    this.grantAuthorityTypeCode = obj && obj.grantAuthorityTypeCode;
    this.grantAuthorityTypeDescription = obj && obj.grantAuthorityTypeDescription;
    this.grantBaseAnnualDollarAmount = obj && obj.grantBaseAnnualDollarAmount;
    this.grantCancellationNotificationPeriodQuantity = obj && obj.grantCancellationNotificationPeriodQuantity;
    this.grantCapitalLeaseCriteriaCode = obj && obj.grantCapitalLeaseCriteriaCode;
    this.grantCapitalLeaseCriteriaDescription = obj && obj.grantCapitalLeaseCriteriaDescription;
    this.grantEndDate = obj && obj.grantEndDate;
    this.grantMaintenanceIndicator = obj && obj.grantMaintenanceIndicator;
    this.grantParkingIndicator = obj && obj.grantParkingIndicator;
    this.grantProgramFundCode = obj && obj.grantProgramFundCode;
    this.grantStartDate = obj && obj.grantStartDate;
    this.grantStatusCode = obj && obj.grantStatusCode;
    this.grantStatusName = obj && obj.grantStatusName;
    this.grantTenantImprovementAllowanceIndicator = obj && obj.grantTenantImprovementAllowanceIndicator;
    this.grantTermPeriodQuantity = obj && obj.grantTermPeriodQuantity;
    this.granteeOrganizationCode = obj && obj.granteeOrganizationCode;
    this.granteeOrganizationName = obj && obj.granteeOrganizationName;
    this.grantorOrganizationCode = obj && obj.grantorOrganizationCode;
    this.grantorOrganizationName = obj && obj.grantorOrganizationName;
    this._metadata = obj && obj._metadata || new Metadata();
  }
}
