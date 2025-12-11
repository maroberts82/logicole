package logicole.common.datamodels.communications.ehr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EhrTestStatusRecord extends PersistedEntity {
    @LcJsonFormatDate
    public Date entryDate;
    public String dodaac;
    public String customerAccountId;
    public String purchaseOrderStatusType;
    public String purchaseOrderNumber;
    public String message;
}
