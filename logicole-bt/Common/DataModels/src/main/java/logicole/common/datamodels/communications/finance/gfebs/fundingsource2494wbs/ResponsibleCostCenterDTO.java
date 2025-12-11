package logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs;

import java.util.ArrayList;
import java.util.List;

public class ResponsibleCostCenterDTO {
    public ResponsibleCostCenterHeaderDTO header;
    public List<ResponsibleCostCenterDetailDTO> detail;

    public ResponsibleCostCenterDTO() {
        detail = new ArrayList<>();
    }
}