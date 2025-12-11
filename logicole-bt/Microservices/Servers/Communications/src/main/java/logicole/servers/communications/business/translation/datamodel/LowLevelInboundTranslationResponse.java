package logicole.servers.communications.business.translation.datamodel;

import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;

import java.util.ArrayList;
import java.util.List;

public class LowLevelInboundTranslationResponse {
    public List<BaseInboundObject> translationResults;
    public List<TranslationError> translationErrors;
    public List<String> dmlssStyleResults;

    public ERequestType type;
    public ERequestSubtype subtype;

    public LowLevelInboundTranslationResponse() {
        translationResults = new ArrayList<>();
        translationErrors = new ArrayList<>();
        dmlssStyleResults = new ArrayList<>();
    }
}