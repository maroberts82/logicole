package logicole.servers.communications.business.translation.utility;

import logicole.servers.communications.business.translation.datamodel.TranslationError;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class TranslationErrorUtility {
    private List<TranslationError> translationErrors;

    private TranslationErrorUtility() {
        translationErrors = new ArrayList<>();
    }

    public static TranslationErrorUtility build() {
        return new TranslationErrorUtility();
    }

	public void addTranslationError(String errorMessage, String location, String valueInError,
            String jsonObject) {
        TranslationError xError = new TranslationError();
        xError.errorMessage = errorMessage;
        xError.location = location;
        xError.originalData = jsonObject;
        xError.valueInError = valueInError;
        translationErrors.add(xError);
    }

    public List<TranslationError> getTranslationErrors() {
        return translationErrors;
    }
}
