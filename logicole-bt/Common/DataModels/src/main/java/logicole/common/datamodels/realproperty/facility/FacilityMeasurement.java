package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.lookupdata.facility.MeasurementTypeRef;

import java.util.List;

public class FacilityMeasurement extends PersistedEntity {
    public FacilityRef facilityRef;
    public MeasurementTypeRef measurementTypeRef;
    public Double value;
    public String uomCode; // Unit of Measure
    public List<RealPropertyDataSyncResponse> dataSyncResponses;
}