package logicole.common.datamodels.abi.item;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class ItemTaskRequestDetail {
    @JsonIgnore
    public static final String INFORMATION = "Information";
    @JsonIgnore
    public static final String WARNING = "Warning";
    @JsonIgnore
    public static final String ERROR = "Error";

    @LcJsonFormatDate
    public Date entryDate;
    public String category;
    public String requestId;
    public String detailLevel;
    public String message;
    public String exceptionText;
}
