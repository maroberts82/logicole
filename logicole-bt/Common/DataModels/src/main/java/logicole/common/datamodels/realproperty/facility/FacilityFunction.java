package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;

import java.util.ArrayList;
import java.util.List;

public class FacilityFunction extends PersistedEntity {
    public FacilityRef facilityRef;
    public String categoryCodeId;
    public Double functionalGrossAreaValue;
    public String functionalGrossAreaUomCode;
    public String primaryLocation;
    public List<RealPropertyDataSyncResponse> dataSyncResponses = new ArrayList<>();
}
