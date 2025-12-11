package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityFunctionTranslationWrapper {
    public FacilityFunction facilityFunction;
    public CategoryCode categoryCode;
    public Facility relatedFacility;
    public ImageData imageData;
    public ERealPropertyAction action;
}

