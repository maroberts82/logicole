package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProfileSection {
    IDENTIFICATION("Identification"),
    STATUS("Status"),
    ORGANIZATION_ACCESS("Organization Access"),
    ROLES("Roles"),
    ASSIGNABLE_ROLES("Assignable Roles"),
    INVITATION("Invitation");

    public final String displayText;

    EProfileSection(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }
}
