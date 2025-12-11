package logicole.common.datamodels.finance.fundingsource;

import com.fasterxml.jackson.annotation.JsonValue;
import logicole.common.general.exception.ApplicationException;
import org.apache.commons.lang3.StringUtils;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum EFundingSourceSubType {
    LOG("Log", true),
    STOCK("Stock", true),
    SUPPLEMENTAL("Supplemental", true),
    ADMINISTRATIVE("Administrative"),
    ASSEMBLAGE_ADMINISTRATIVE("Assemblage Administrative"),
    WBS("Work Breakdown Structure (WBS)", true),
    MEMORANDUM("Memorandum"),
    CUSTOMER("Customer"),
    OTHER_PROCUREMENT("Other Procurement"),
    TRANSPORTATION("Transportation");


    public final String displayText;
    public final boolean isWbs;

    EFundingSourceSubType(String displayText) {
        this.displayText = displayText;
        this.isWbs = false;
    }
    EFundingSourceSubType(String displayText, boolean isWbs) {
        this.displayText = displayText;
        this.isWbs = isWbs;
    }

    @BsonIgnore
    public static List<EFundingSourceSubType> getWbsTypes() {
        return Stream.of(EFundingSourceSubType.values())
                    .filter(subType -> subType.isWbs)
                    .collect(Collectors.toList());
    }

    public static EFundingSourceSubType fromDisplayText(String displayText) {
        String findText = displayText.replaceAll("_", " ");
        Optional<EFundingSourceSubType> optional = Arrays.stream(values()).filter(val -> StringUtils.equalsIgnoreCase(val.displayText, findText)).findFirst();
        if (optional.isEmpty()) {
            throw new ApplicationException("Enumeration value not found - " + displayText);
        }
        return optional.get();
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

}
