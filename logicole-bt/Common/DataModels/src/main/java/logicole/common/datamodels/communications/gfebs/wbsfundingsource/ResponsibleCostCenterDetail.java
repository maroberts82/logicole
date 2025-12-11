package logicole.common.datamodels.communications.gfebs.wbsfundingsource;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "wbsElement",
        "shortDescription",
        "fund",
        "fundsCenter",
        "functionalArea",
        "fundedProgram",
        "investmentProfile",
        "systemStatus",
        "userStatus",
        "availableBudget",
        "responsibleCostCenter",
        "fundedProgramType",
        "requestingCostCenterNonOUID",
        "requestingCostCenter",
        "bpn",
        "reqCostCenterDescription",
        "reqCostCenterTelephone",
        "reqCostCenterCountry",
        "reqCostCenterTitle",
        "reqCostCenterName1",
        "reqCostCenterName2",
        "reqCostCenterName3",
        "reqCostCenterName4",
        "reqCostCenterCity",
        "reqCostCenterDistrict",
        "reqCostCenterStreet",
        "reqCostCenterPOBox",
        "reqCostCenterPostalCode",
        "reqCostCenterPOBoxPostalCode",
        "reqCostCenterRegion"
})
public class ResponsibleCostCenterDetail {

    @XmlElement(name = "WBSElement", required = true)
    public String wbsElement;
    @XmlElement(name = "ShortDescription", required = true)
    public String shortDescription;
    @XmlElement(name = "Fund", required = true)
    public String fund;
    @XmlElement(name = "FundsCenter", required = true)
    public String fundsCenter;
    @XmlElement(name = "FunctionalArea", required = true)
    public String functionalArea;
    @XmlElement(name = "FundedProgram", required = true)
    public String fundedProgram;
    @XmlElement(name = "InvestmentProfile")
    public String investmentProfile;
    @XmlElement(name = "SystemStatus", required = true)
    public String systemStatus;
    @XmlElement(name = "UserStatus", required = true)
    public String userStatus;
    @XmlElement(name = "AvailableBudget", required = true)
    public MonetaryValue availableBudget;
    @XmlElement(name = "ResponsibleCostCenter", required = true)
    public String responsibleCostCenter;
    @XmlElement(name = "FundedProgramType", required = true)
    public String fundedProgramType;
    @XmlElement(name = "RequestingCostCenterNonOUID", required = true)
    public String requestingCostCenterNonOUID;
    @XmlElement(name = "RequestingCostCenter", required = true)
    public String requestingCostCenter;
    @XmlElement(name = "BPN")
    public String bpn;
    @XmlElement(name = "ReqCostCenterDescription", required = true)
    public String reqCostCenterDescription;
    @XmlElement(name = "ReqCostCenterTelephone")
    public String reqCostCenterTelephone;
    @XmlElement(name = "ReqCostCenterCountry")
    public String reqCostCenterCountry;
    @XmlElement(name = "ReqCostCenterTitle")
    public String reqCostCenterTitle;
    @XmlElement(name = "ReqCostCenterName1")
    public String reqCostCenterName1;
    @XmlElement(name = "ReqCostCenterName2")
    public String reqCostCenterName2;
    @XmlElement(name = "ReqCostCenterName3")
    public String reqCostCenterName3;
    @XmlElement(name = "ReqCostCenterName4")
    public String reqCostCenterName4;
    @XmlElement(name = "ReqCostCenterCity")
    public String reqCostCenterCity;
    @XmlElement(name = "ReqCostCenterDistrict")
    public String reqCostCenterDistrict;
    @XmlElement(name = "ReqCostCenterStreet")
    public String reqCostCenterStreet;
    @XmlElement(name = "ReqCostCenterPOBox")
    public String reqCostCenterPOBox;
    @XmlElement(name = "ReqCostCenterPostalCode")
    public String reqCostCenterPostalCode;
    @XmlElement(name = "ReqCostCenterPOBoxPostalCode")
    public String reqCostCenterPOBoxPostalCode;
    @XmlElement(name = "ReqCostCenterRegion")
    public String reqCostCenterRegion;
}