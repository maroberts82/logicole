export class RpimAssetReview {
  public realPropertySiteUniqueIdentifier: string;
  public realPropertyUniqueIdentifier: string;
  public facilityNumber: string;
  public assetReviewDate: string;
  public assetReviewFairMarketValueAmount: string;
  public assetReviewTypeCode: string;
  public assetReviewTypeName: string;

  constructor(obj?: RpimAssetReview) {
    this.realPropertySiteUniqueIdentifier = obj && obj.realPropertySiteUniqueIdentifier || '';
    this.realPropertyUniqueIdentifier = obj && obj.realPropertyUniqueIdentifier || '';
    this.facilityNumber = obj && obj.facilityNumber || '';
    this.assetReviewDate = obj && obj.assetReviewDate || '';
    this.assetReviewFairMarketValueAmount = obj && obj.assetReviewFairMarketValueAmount || '';
    this.assetReviewTypeCode = obj && obj.assetReviewTypeCode || '';
    this.assetReviewTypeName = obj && obj.assetReviewTypeName || '';
  }
}
