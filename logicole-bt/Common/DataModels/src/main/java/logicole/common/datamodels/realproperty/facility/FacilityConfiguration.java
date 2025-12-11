package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityConfiguration extends PersistedEntity {
    public FacilityRef facilityRef = new FacilityRef();
    public String designCategoryCodeId;
    public Double designSizeQty;
    public String designSizeUom;
    public Integer dmlssConfigSerial;
    public List<RealPropertyDataSyncResponse> dataSyncResponses = new ArrayList<>();
}
