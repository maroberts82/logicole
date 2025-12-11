package logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs;

import logicole.common.datamodels.MonetaryValue;

import java.util.Objects;

public class ResponsibleCostCenterDetailDTO {
    public String wbsElement;
    public String shortDescription;
    public String fund;
    public String fundsCenter;
    public String functionalArea;
    public String fundedProgram;
    public String investmentProfile;
    public String systemStatus;
    public String userStatus;
    public MonetaryValue availableBudget;
    public String responsibleCostCenter;
    public String fundedProgramType;
    public String requestingCostCenterNonOUID;
    public String requestingCostCenter;
    public String bpn;
    public String reqCostCenterDescription;
    public String reqCostCenterTelephone;
    public String reqCostCenterCountry;
    public String reqCostCenterTitle;
    public String reqCostCenterName1;
    public String reqCostCenterName2;
    public String reqCostCenterName3;
    public String reqCostCenterName4;
    public String reqCostCenterCity;
    public String reqCostCenterDistrict;
    public String reqCostCenterStreet;
    public String reqCostCenterPOBox;
    public String reqCostCenterPostalCode;
    public String reqCostCenterPOBoxPostalCode;
    public String reqCostCenterRegion;

    public int hashCode;

    public int generateHashCode() {
        return Objects.hash(wbsElement, shortDescription, fund, fundsCenter, functionalArea, fundedProgram,
                investmentProfile, systemStatus, userStatus, responsibleCostCenter, fundedProgramType,
                requestingCostCenterNonOUID, requestingCostCenter, bpn, reqCostCenterDescription,
                reqCostCenterTelephone, reqCostCenterCountry, reqCostCenterTitle, reqCostCenterName1,
                reqCostCenterName2, reqCostCenterName3, reqCostCenterName4, reqCostCenterCity, reqCostCenterDistrict,
                reqCostCenterStreet, reqCostCenterPOBox, reqCostCenterPostalCode, reqCostCenterPOBoxPostalCode,
                reqCostCenterRegion);
    }
}