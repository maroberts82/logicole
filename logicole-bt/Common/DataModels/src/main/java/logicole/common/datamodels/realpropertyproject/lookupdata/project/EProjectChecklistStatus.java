package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProjectChecklistStatus {
    APPROVED("Approved"),
    AWAITINGAPPROVAL("Awaiting Approval"),
    PENDING("Pending"),
    INPROGRESS("In Progress"),
    DEFERRED("Deferred"),
    COMPLETED("Completed");

    public final String displayText;

    EProjectChecklistStatus(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}


