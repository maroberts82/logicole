package logicole.common.datamodels.communications.finance.gfebs.acknowledgement40xx;

import java.util.ArrayList;
import java.util.List;

public class AcknowledgementDocumentDTO {
    public AcknowledgementHeaderDTO header;
    public List<AcknowledgementDetailDTO> details;

    public AcknowledgementDocumentDTO() {
        header = new AcknowledgementHeaderDTO();
        details = new ArrayList<>();
    }
}
