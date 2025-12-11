package logicole.common.datamodels.communications.pricelookup;

import java.util.ArrayList;
import java.util.List;

public class InboundTranslationResponse {
    public String acceptanceStatement;
    public List<String> plwsEnvelopes;
    public List<String> dmlssStyleResults;
    public String formattedErrors;
    public String plwsCallStatement;

    public InboundTranslationResponse() {
        plwsEnvelopes = new ArrayList<>();
        dmlssStyleResults = new ArrayList<>();
    }
}
