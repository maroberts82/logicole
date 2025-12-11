package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.RealPropertyFunding;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCodeRef;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class ConstructionFundDetail {
    public String fiscalYear;
    public OrganizationCodeRef organizationCodeRef;
    public RealPropertyFunding funding;
    public MonetaryValue committedAmount;
    public MonetaryValue obligatedAmount;
    public MonetaryValue availableAmount;
}
