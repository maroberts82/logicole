package logicole.common.datamodels.finance.fundingsource;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EFundingSourceFieldName {
    ACCOUNTING_CLASSIFICATION("accountingClassificationCode"),
    BILLED_SERVICE_CODE("billedServiceCode"),
    PROJECT_DESCRIPTION("projectDescription"),
    LIMIT_CODE("limitCode"),
    FUND_ID("fundId"),
    FUNDED_PROGRAM("fundedProgram"),
    RESPONSIBLE_COST_CENTER("responsibleCostCenter"),
    REQUESTING_COST_CENTER("requestingCostCenter"),
    COST_CENTER_NON_OUID("costCenterNonOuid"),
    COST_CENTER_DESCRIPTION("costCenterDescription"),
    COST_CENTER_COUNTRY("costCenterCountry"),
    COST_CENTER_NAME3("costCenterName3"),
    COST_CENTER_NAME4("costCenterName4"),
    COST_CENTER_POSTAL_CODE("costCenterPostalCode"),
    BUSINESS_PARTNER_NUMBER("businessPartnerNumber"),
    FUND_NUMBER("fundNumber"),
    FUND_SOURCE("fundSource"),
    FUND_DESCRIPTION("fundDescription");

    public final String displayText;

    EFundingSourceFieldName(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

}
