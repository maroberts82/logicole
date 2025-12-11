import {FacilityRef} from './facility-ref.model';
import {AssetReviewType} from './asset-review-type.model';

export class FacilityReview {
  public id: string;
  public facilityRef: FacilityRef;
  public reviewDate: string;
  public assetReviewTypeRef: AssetReviewType;
  public fairMarketValue: number = 0.0;
  public assetReviewIdentifier: string = '';
  public assetReviewDescription: string = '';
  public isMarkedForDelete: boolean = false;

  // PT only
  public isReadOnly: boolean = false;


  constructor(obj?: FacilityReview) {
    this.id = obj && obj.id;
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.reviewDate = obj && obj.reviewDate || '';
    this.assetReviewTypeRef = obj && obj.assetReviewTypeRef || new AssetReviewType();
    this.fairMarketValue = obj && obj.fairMarketValue || null;
    this.assetReviewIdentifier = obj && obj.assetReviewIdentifier || '';
    this.assetReviewDescription = obj && obj.assetReviewDescription || '';

    this.isReadOnly = obj && obj.isReadOnly || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
