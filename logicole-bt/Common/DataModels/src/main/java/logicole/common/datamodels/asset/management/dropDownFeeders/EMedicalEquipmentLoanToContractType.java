package logicole.common.datamodels.asset.management.dropDownFeeders;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.List;
import java.util.stream.Collectors;

public enum EMedicalEquipmentLoanToContractType {
    EXTERNAL_ORGANIZATION("Cooperative Agreement", true),
    DOD_CONTRACT_FAR("DOD Contract (FAR)", true),
    DOD_CONTRACT_NON_FAR("DOD Contract (Non-FAR)", true),
    GRANT("Grant", true),
    INTERGOVERNMENTAL("Intergovernmental", true),
    INTERNATIONAL_AGREEMENT("Internantional Agreement", true),
    INTRAGOVERNMENTAL("Intragovernmental", true),
    MICROPURCHASE("Micro Purchase", true),
    NON_DOD_CONTRACT_FAR("Non-DOD Contract (FAR", true),
    NON_DOD_CONTRACT_NON_FAR("Non-DOD Contract (Non-FAR", true);

    public final String displayText;
    public final boolean isActive;

    private static List<String> displayTextList = null;

    EMedicalEquipmentLoanToContractType(String displayText, boolean isActive) {
        this.isActive = isActive;
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList == null) {
            displayTextList = java.util.Arrays.stream(values())
                                              .map(v -> v.displayText)
                                              .collect(Collectors.toUnmodifiableList());
        }
        return displayTextList;
    }

    public static List<String> getActiveDisplayTextList() {
        if (displayTextList == null) {
            displayTextList = java.util.Arrays.stream(values())
                    .filter(i -> i.isActive)
                    .map(v -> v.displayText)
                    .collect(Collectors.toUnmodifiableList());
        }
        return displayTextList;
    }
}
