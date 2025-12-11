package logicole.common.datamodels.space;

import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCodeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisIdRef;
import logicole.common.datamodels.space.lookupdata.SpaceTypeRef;

public class RoomClassification {
    public String roomId;
    public SpaceTypeRef currentSpaceTypeRef;
    public String currentCode;
    public SpaceTypeRef designSpaceTypeRef;
    public String designCode;
    public DmisIdRef dmisIdRef;
    public CategoryCodeRef categoryCodeRef;
}
