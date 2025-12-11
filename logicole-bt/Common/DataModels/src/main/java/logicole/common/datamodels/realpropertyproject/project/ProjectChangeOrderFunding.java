package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.DmlssRealPropertyFunding;
import logicole.common.datamodels.realproperty.RealPropertyFunding;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectChangeOrderFunding {
    public String fundedFiscalYear;
    @LcJsonFormatDate
    public Date fundedChangeOrderDate;
    public MonetaryValue actualChangeOrderAmt;
    public MonetaryValue estimateChangeOrderAmt;
    public RealPropertyFunding fundingInfo;
    public DmlssRealPropertyFunding dmlssRealPropertyFunding;
}
