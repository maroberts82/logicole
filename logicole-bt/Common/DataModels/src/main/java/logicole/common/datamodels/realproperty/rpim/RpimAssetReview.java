package logicole.common.datamodels.realproperty.rpim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpimAssetReview extends PersistedEntity {
    public String realPropertySiteUniqueIdentifier;
    public String realPropertyUniqueIdentifier;
    public String facilityNumber;
    public String assetReviewDate;
    public String assetReviewFairMarketValueAmount;
    public String assetReviewTypeCode;
    public String assetReviewTypeName;
}
