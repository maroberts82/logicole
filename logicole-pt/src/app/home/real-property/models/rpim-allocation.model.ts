export class RpimAllocation {
  public realPropertySiteUniqueIdentifier: string;
  public facilityNumber: string;
  public realPropertyUniqueIdentifier: string;
  public assetAllocationCurrentUseCATCode: string;
  public assetAllocationCurrentUseFACCode: string;
  public assetAllocationCurrentUseFACName: string;
  public assetAllocationOperationalFundSourceCode: string;
  public assetAllocationOperationalFundingOrganizationCode: string;
  public assetAllocationOperationalFundingOrganizationName: string;
  public assetAllocationSharedUseIndicator: string;
  public assetAllocationSizeQuantity: string;
  public assetAllocationSizeUnitOfMeasureCode: string;
  public assetAllocationSizeUnitOfMeasureName: string;
  public assetAllocationSustainmentFundCode: string;
  public assetAllocationSustainmentOrganizationCode: string;
  public assetAllocationSustainmentOrganizationName: string;
  public assetAllocationUserOrganizationCode: string;
  public assetAllocationUserOrganizationName: string;
  public reimbursableAgreementSupportCode: string;
  public reimbursableAgreementSupportDescription: string;
  constructor(obj?: RpimAllocation) {
    this.realPropertySiteUniqueIdentifier = obj && obj.realPropertySiteUniqueIdentifier || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.realPropertyUniqueIdentifier = obj && obj.realPropertyUniqueIdentifier || '';
    this.assetAllocationCurrentUseCATCode = obj && obj.assetAllocationCurrentUseCATCode || '';
    this.assetAllocationCurrentUseFACCode = obj && obj.assetAllocationCurrentUseFACCode || '';
    this.assetAllocationCurrentUseFACName = obj && obj.assetAllocationCurrentUseFACName || '';
    this.assetAllocationOperationalFundSourceCode = obj && obj.assetAllocationOperationalFundSourceCode || '';
    this.assetAllocationOperationalFundingOrganizationCode = obj && obj.assetAllocationOperationalFundingOrganizationCode || '';
    this.assetAllocationOperationalFundingOrganizationName = obj && obj.assetAllocationOperationalFundingOrganizationName || '';
    this.assetAllocationSharedUseIndicator = obj && obj.assetAllocationSharedUseIndicator || '';
    this.assetAllocationSizeQuantity = obj && obj.assetAllocationSizeQuantity || '';
    this.assetAllocationSizeUnitOfMeasureCode = obj && obj.assetAllocationSizeUnitOfMeasureCode || '';
    this.assetAllocationSizeUnitOfMeasureName = obj && obj.assetAllocationSizeUnitOfMeasureName || '';
    this.assetAllocationSustainmentFundCode = obj && obj.assetAllocationSustainmentFundCode || '';
    this.assetAllocationSustainmentOrganizationCode = obj && obj.assetAllocationSustainmentOrganizationCode || '';
    this.assetAllocationSustainmentOrganizationName = obj && obj.assetAllocationSustainmentOrganizationName || '';
    this.assetAllocationUserOrganizationCode = obj && obj.assetAllocationUserOrganizationCode || '';
    this.assetAllocationUserOrganizationName = obj && obj.assetAllocationUserOrganizationName || '';
    this.reimbursableAgreementSupportCode = obj && obj.reimbursableAgreementSupportCode || '';
    this.reimbursableAgreementSupportDescription = obj && obj.reimbursableAgreementSupportDescription || '';
  }
}
