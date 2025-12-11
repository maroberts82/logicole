package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import logicole.common.datamodels.communications.x12.X12Document;

public class LowLevelOutboundTranslationResponse {
    public X12Document x12Document;
    public List<TranslationError> translationErrors; 

    public LowLevelOutboundTranslationResponse() {
        translationErrors = new ArrayList<>();
    }

    @Override
    public String toString() {
        AtomicReference<String> result = new AtomicReference<>();
        result.set(x12Document.getCurrentDocumentBuffer());
        result.set(result.get().concat(System.lineSeparator()));
        translationErrors.forEach(error -> {
            result.set(result.get().concat(error.toString()));
            result.set(result.get().concat(System.lineSeparator()));
        });

        return result.get();
    }
}
