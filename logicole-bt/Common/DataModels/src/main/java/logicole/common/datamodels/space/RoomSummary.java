package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.system.TagRef;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true, value = {"_metadata"})
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class RoomSummary extends PersistedEntity {
    public String siteName;
    public String facilityName;
    public String facilityNumber;
    public String floorNumber;
    public String roomNumber;
    public String localRoomNumber;
    public String roomName;
    public String roomType;
    public Double primaryRoomSize;
    public String primaryOrganizationName;
    public String primaryOrganizationIdentifier;
    public String primaryDepartmentName;
    public String primaryDepartmentIdentifier;
    public String dmisName;
    public Boolean isRoomActive;
    public String zoneRefName;
    public Date lastAuditDate;
    public String lastAuditBy;
    public String categoryCode;
    public String cleaningRequirementRefName;
    public String currentCode;
    public String currentRoomType;
    public String designCode;
    public String designRoomType;
    public String signageName;
    public List<TagRef> tagRefList;
    public Boolean isVacant;
}
