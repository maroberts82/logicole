package logicole.common.datamodels.space;

import logicole.common.datamodels.realproperty.facility.FacilityRef;

import java.util.ArrayList;
import java.util.List;

public class RoomHeader {
	public String roomId;
	public String localName;
    public String identifier;
    public String localNumber;
    public FloorRef floorRef;
    public FacilityRef facilityRef;
    public List<ZoneRef> zoneRefs = new ArrayList<>();
    public Boolean isRecordActive;
}
