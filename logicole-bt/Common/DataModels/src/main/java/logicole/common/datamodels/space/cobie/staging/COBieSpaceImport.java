package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieSpaceImport extends COBieImportBase {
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
}
