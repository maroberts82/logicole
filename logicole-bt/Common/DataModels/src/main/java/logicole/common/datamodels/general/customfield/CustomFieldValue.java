package logicole.common.datamodels.general.customfield;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomFieldValue {

    public CustomFieldRef customFieldRef = new CustomFieldRef();

    public String valString;
    @LcJsonFormatDate
    public Date valDate;
    public Integer valInteger;
    public MonetaryValue valCurrency;
}
