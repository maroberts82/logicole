package logicole.common.datamodels.abi.staging;

import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.constants.DateAndTime;

import java.util.Date;

public class AbiDownloadFile extends PersistedEntity {
    public String id;
    public String fileManagerId;
    public EAbiFileType fileType;
    public String filename;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_TIME_PATTERN)
    public Date fileDate;
    public long fileSize;
}
