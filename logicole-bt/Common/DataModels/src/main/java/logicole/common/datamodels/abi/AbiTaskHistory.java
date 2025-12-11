package logicole.common.datamodels.abi;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class AbiTaskHistory extends PersistedEntity {
    public String category;
    public String requestId;
    public String logLevel;
    @LcJsonFormatDate
    public Date entryDate;
    public String message;
    public String userPkiDn;
    public String exceptionText;


    public AbiTaskHistory() {
    }

    public AbiTaskHistory(String category, String requestId, String logLevel, String message, String pkiDn) {
        this(category, requestId, logLevel, message, pkiDn, null);
    }

    public AbiTaskHistory(String category, String requestId, String logLevel, String message, String pkiDn, String exceptionText) {
        this.category = category;
        this.requestId = requestId;
        this.logLevel = logLevel;
        this.entryDate = new Date();
        this.message = message;
        this.userPkiDn = pkiDn;
        this.exceptionText = exceptionText;
    }
}
