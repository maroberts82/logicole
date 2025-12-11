package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.lookupdata.facility.NfpaConstructionTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.OccupancyTypeRef;

import java.util.ArrayList;
import java.util.List;

public class FacilityOccupancy extends PersistedEntity {
    public FacilityRef facilityRef = new FacilityRef();
    public OccupancyTypeRef occupancyTypeRef = new OccupancyTypeRef();
    public NfpaConstructionTypeRef nfpaConstructionTypeRef = new NfpaConstructionTypeRef();
    public Integer dmlssOccupancySerial;
    public List<RealPropertyDataSyncResponse> dataSyncResponses = new ArrayList<>();
}