package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;
import logicole.common.datamodels.space.lookupdata.SpaceCode;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class RoomMetadata extends PersistedEntity {
    public String installationName;

    public String facilityNumber;
    public String facilityName;

    public String floorNumber;
    public String floorPlanName;

    public String roomId;
    public String roomType;
    public String roomNumber;
    public String localName;
    public SpaceCode currentCode;
    public SpaceCode designCode;
    public CategoryCode categoryCode;
    public String signageName;
    public String lastAuditBy;
    public Date lastAuditDate;
    public boolean isVacant;
    public List<RoomAttribute> attributes = new ArrayList<>();

    public Double area;
    public EMeasurementUnit areaUnit;
    public Double perimeter;
    public EMeasurementUnit perimeterUnit;

    public String meprsCode;
    public String officeSymbol;
    public String departmentName;

    public Double areaCleaned;
    public EMeasurementUnit areaCleanedUom;
    public String cleaningRequirementText;
    public String cleaningRequirementNumber;
}
