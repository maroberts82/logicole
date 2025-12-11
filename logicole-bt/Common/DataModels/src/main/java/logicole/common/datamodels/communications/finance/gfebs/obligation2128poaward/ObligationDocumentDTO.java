package logicole.common.datamodels.communications.finance.gfebs.obligation2128poaward;

import java.util.ArrayList;
import java.util.List;

public class ObligationDocumentDTO {
    public ObligationHeaderDTO obligationHeader;
    public List<ObligationDetailDTO> details;

    public ObligationDocumentDTO() {
        obligationHeader = new ObligationHeaderDTO();
        details = new ArrayList<>();
    }
}
