package logicole.common.datamodels.space;

import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

import java.util.List;

public class GraphicalSearchRecord {

    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public FloorRef floorRef;
    public List<Space> roomList;
    public int numberOfRooms;
    public String floorPlanName;
}
