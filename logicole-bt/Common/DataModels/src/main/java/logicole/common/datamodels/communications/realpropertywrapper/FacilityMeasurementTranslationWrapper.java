package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityMeasurementTranslationWrapper {
    public FacilityMeasurement facilityMeasurement;
    public CategoryCode categoryCode;
    public Facility relatedFacility;
    public ImageData imageData;
    public ERealPropertyAction action;
}
