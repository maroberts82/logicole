package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityReview;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityReviewTranslationWrapper {
    public FacilityReview facilityReview;
    public Facility relatedFacility;
    public ImageData imageData;
    public ERealPropertyAction action;
}