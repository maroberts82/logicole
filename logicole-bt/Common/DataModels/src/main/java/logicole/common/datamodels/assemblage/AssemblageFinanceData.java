package logicole.common.datamodels.assemblage;

import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.ArrayList;

public class AssemblageFinanceData {

    public OrganizationRef organizationRef;
    public String fiscalYear;
    public String fundNumber;
    public String fundType;
    public String fundSource;
    public String expirationDate;
    public String projectCenter;

    public FundingNodeRef direct;
    public FundingNodeRef sales;
    public ArrayList<FundingNodeRef> expenseCenters = new ArrayList<>();
}
