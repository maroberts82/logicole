package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.DmlssRealPropertyFunding;
import logicole.common.datamodels.realproperty.RealPropertyFunding;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CostSummary {
    @LcJsonFormatDate
    public Date createdDate;
    public MonetaryValue labor;
    public RealPropertyFunding laborFunding;
    public MonetaryValue parts;
    public RealPropertyFunding partsFunding;
    public MonetaryValue material;
    public RealPropertyFunding materialFunding;
    public MonetaryValue total;
    public List<DmlssRealPropertyFunding> dmlssRealPropertyFundingList;
}
