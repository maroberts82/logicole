package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.WordSubstitution;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.WordSubstitutionDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.regex.Pattern;

@ApplicationScoped
public class WordSubstitutionValidator extends BaseManager implements ICollectionValidator<WordSubstitution> {
    @Inject
    private WordSubstitutionDao wordSubstitutionDao;

    String regex = "^([A-Z][a-z]*[ \\t\\r\\n\\v\\f])*([A-Z][a-z]*)$"; // Camel Case Word

    @Override
    public CollectionValidationResult validateBeforeUpsert(WordSubstitution recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            String id = recordToUpsert.getId();
            String searchWord = recordToUpsert.searchWord;
            String replacementWord = recordToUpsert.replacementWord;


            if (StringUtil.isEmptyOrNull(searchWord) || StringUtil.isEmptyOrNull(replacementWord)) {
                result.validationMessages.add("Record must contain values for both searchWord and replacementWord.");
            } else if (Pattern.matches(regex, replacementWord)) {
                result.validationMessages.add("A replacementWord Should not be in Title case as that is the default");
            } else {
                WordSubstitution existingRecord = (StringUtil.isEmptyOrNull(id)) ? null : wordSubstitutionDao.findById(id);
                WordSubstitution recordThatMatches = wordSubstitutionDao.getBySearchWord(searchWord);
                if ((StringUtil.isEmptyOrNull(id)) || (existingRecord == null)) {
                    if (recordThatMatches != null) {
                        result.validationMessages.add("A record with a searchWord of '" + searchWord + "' already exists.");
                    }
                } else if (recordThatMatches != null && recordThatMatches._id != null && !recordThatMatches.getId().equals(id)) {
                    result.validationMessages.add("A record with a searchWord of '" + searchWord + "' already exists.");
                }
            }

        } else {
            result.validationMessages.add("Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }
}
