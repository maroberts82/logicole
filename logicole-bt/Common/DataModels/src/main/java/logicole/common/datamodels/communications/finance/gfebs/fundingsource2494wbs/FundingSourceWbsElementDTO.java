package logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs;

import java.util.ArrayList;
import java.util.List;

public class FundingSourceWbsElementDTO {
    public WbsElementHeaderDTO header;
    public List<ResponsibleCostCenterDTO> responsibleCostCenter;

    public FundingSourceWbsElementDTO() {
        responsibleCostCenter = new ArrayList<>();
    }
}
