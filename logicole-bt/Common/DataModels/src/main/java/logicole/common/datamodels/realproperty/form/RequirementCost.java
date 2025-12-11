package logicole.common.datamodels.realproperty.form;

import java.util.List;

public class RequirementCost {
    public String title;
    public String estimateWorkAmt;
    public String costSubTotalText;
    public double costSubTotal;
    public String costAdjustedSubTotalText;
    public double costAdjustedSubTotal;
    public String costPackageAdjustedSubTotalText;
    public double costPackageAdjustedSubTotal;
    public List<CostEstimate> costEstimates;
}
