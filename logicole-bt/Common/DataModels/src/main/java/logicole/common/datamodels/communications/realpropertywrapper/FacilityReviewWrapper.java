package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityReview;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityReviewWrapper extends BaseFacilityWrapper{
    public final FacilityReview facilityReview;

    public FacilityReviewWrapper(FacilityReview facilityReview, ERealPropertyAction action){
        super(facilityReview.getId(), facilityReview.facilityRef.siteDodaac, ERealPropertyType.FACILITY_REVIEW, action);
        this.facilityReview = facilityReview;
    }
}