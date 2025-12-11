package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AbiTempDataRecord extends PersistedEntity {
    public String tempDataId;
    @LcJsonFormatDate
    public Date entryDate;
    public Integer lineNumber;
    public String lineType;
    public String dataRecord;
}
