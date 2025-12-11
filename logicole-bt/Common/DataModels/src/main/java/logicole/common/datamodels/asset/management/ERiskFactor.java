package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum ERiskFactor {
    CAT_4("CAT 4-Negligible"),
    CAT_3("CAT 3-Marginal"),
    CAT_2("CAT 2-Critical"),
    CAT_1("CAT 1-Catastrophic");

    private static List<String> displayTextList = new ArrayList<>();

    public final String displayText;

    ERiskFactor(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList != null) {
            if (displayTextList.size() == 0){
                displayTextList = Arrays.stream(values())
                        .map(v -> v.displayText)
                        .collect(Collectors.toUnmodifiableList());
            }
        }
        return displayTextList;
    }

}
