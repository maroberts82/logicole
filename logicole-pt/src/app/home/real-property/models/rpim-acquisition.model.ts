export class RpimAcquisition {
  public realPropertySiteUniqueIdentifier: string;
  public realPropertyUniqueIdentifier: string;
  public facilityNumber: string;
  public acquisitionBasicCostAmount: string;
  public acquisitionCostAmount: string;
  public acquisitionDate: string;
  public acquisitionFundSourceCode: string;
  public acquisitionMethodCode: string;
  public acquisitionMethodName: string;
  public acquisitionOrganizationCode: string;
  public acquisitionOrganizationName: string;
  public acquisitionOriginalAssetRecordedCostAmount: string;
  constructor(obj?: RpimAcquisition) {
    this.realPropertySiteUniqueIdentifier = obj && obj.realPropertySiteUniqueIdentifier || '';
    this.realPropertyUniqueIdentifier = obj && obj.realPropertyUniqueIdentifier || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.acquisitionBasicCostAmount = obj && obj.acquisitionBasicCostAmount || '';
    this.acquisitionCostAmount = obj && obj.acquisitionCostAmount || '';
    this.acquisitionDate = obj && obj.acquisitionDate || '';
    this.acquisitionFundSourceCode = obj && obj.acquisitionFundSourceCode || '';
    this.acquisitionMethodCode = obj && obj.acquisitionMethodCode || '';
    this.acquisitionMethodName = obj && obj.acquisitionMethodName || '';
    this.acquisitionOrganizationCode = obj && obj.acquisitionOrganizationCode || '';
    this.acquisitionOrganizationName = obj && obj.acquisitionOrganizationName || '';
    this.acquisitionOriginalAssetRecordedCostAmount = obj && obj.acquisitionOriginalAssetRecordedCostAmount || '';
  }
}
