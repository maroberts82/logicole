package logicole.common.datamodels.asset.businesscontact;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EMenuSelectionFields {
    NAME("name", "Service Contact Name"),
    TYPES("types", "Types"),
    DIVISION("division", "Division"),
    ADDRESS_LINE1("address.line1", "Address Line 1"),
    ADDRESS_LINE2("address.line2", "Address Line 2"),
    ADDRESS_CITY("address.city", "City"),
    ADDRESS_STATE("address.state", "State"),
    ADDRESS_ZIP("address.zip", "Zip"),
    CONTACT_FIRST_NAME("contact.firstName", "First Name"),
    CONTACT_LAST_NAME("contact.lastName", "Last Name"),
    CONTACT_TITLE("contact.title", "Title"),
    CONTACT_DUTY_TITLE("contact.dutyTitle", "Duty Title"),
    CONTACT_EMAIL("contact.email", "Email"),
    CONTACT_WEBSITE("contact.website", "Website"),
    SKILL("services.skillRef.name", "Skill"),
    PERSONNEL_FIRST_NAME("services.personnel.contact.firstName", "Personnel First Name"),
    PERSONNEL_LAST_NAME("services.personnel.contact.lastName", "Personnel Last Name"),
    PERSONNEL_TITLE("services.personnel.contact.title", "Personnel Title"),
    PERSONNEL_DUTY_TITLE("services.personnel.contact.dutyTitle", "Personnel Duty Title"),
    PERSONNEL_EMAIL("services.personnel.contact.email", "Personnel Email"),
    PERSONNEL_WEBSITE("services.personnel.contact.website", "Personnel Website");

    public final String field;
    public final String label;

    EMenuSelectionFields(String field, String label) {
        this.field = field;
        this.label = label;
    }

    @JsonValue
    public String getJsonValue() {
        return this.label;
    }

    //TODO: From Tom - this should be removed. We shouldn't be identifying enum values by their label
    public static EMenuSelectionFields fromString(String label) {
        for (EMenuSelectionFields eField : EMenuSelectionFields.values()) {
            if (eField.label.equalsIgnoreCase(label)) {
                return eField;
            }
        }
        throw new IllegalArgumentException("No constant with text " + label + " found");
    }
}
