package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundingSourceField {
    public String name;
    public String value;
    public boolean isEditable;

    public FundingSourceField() {}

    public FundingSourceField(String name, String value) {
        this.name = name;
        this.value = value;
    }
}
