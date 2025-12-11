package logicole.common.datamodels.realpropertyproject;

import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.realproperty.DmlssRealPropertyFunding;
import logicole.common.datamodels.realproperty.RealPropertyFunding;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCodeRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectContractType;

import java.util.Date;

public class RealPropertyProjectFund {
    public String fiscalYear;
    public OrganizationCodeRef organizationCodeRef;
    public RealPropertyFunding funding;
    @JsonFormat
    public Date createdDate;
    public MonetaryValue amount;
    public EProjectContractType contractType;
    public DmlssRealPropertyFunding dmlssRealPropertyFunding;
}
