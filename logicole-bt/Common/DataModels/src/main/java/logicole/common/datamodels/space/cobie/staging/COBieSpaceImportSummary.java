package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieSpaceImportSummary extends COBieImportBase {
    public String localRoomNumber;
    public String cobieSpaceCategoryNumber;
    public String roomFloorNumber;
    public String roomDescription;
    public String signageName;
    public Double usableHeight;
    public Double grossArea;
    public Double roomSize;
    public Double roomPerimeter;
    public String architectRoomName;
    public String departmentName;
    public String serviceName;
    public String meprsCode;
    public String roomCode;

    public SiteRef siteRef;
    public FacilityRef facilityRef;
}
