package logicole.common.general.util.string;

import java.util.List;
import java.util.Map;

public class SentenceCaseTransformer implements ITextTransformer {

    private List<String> excludes;
    private Map<String, String> replacementValues;

    public SentenceCaseTransformer(List<String> excludes, Map<String, String> replacementValues) {
        this.excludes = excludes;
        this.replacementValues = replacementValues;
    }

    @Override
    public String transform(String originalValue, boolean firstWord) {
        String retVal = null;

        if (originalValue != null) {
            String trimmed = originalValue.trim();
            if (firstWord) {
                if (trimmed.length() > 1) {
                    retVal = trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1).toLowerCase();
                } else {
                    retVal = trimmed.toUpperCase();
                }
            } else {
                if (trimmed.toUpperCase().equals("I")) {
                    retVal = trimmed.toUpperCase();
                } else {
                    retVal = trimmed.toLowerCase();
                }
            }
        }
        return retVal;
    }

    @Override
    public String replaceWord(String word) {
        String retVal = null;
        if (replacementValues.containsKey(word)) {
            retVal = replacementValues.get(word);
        }
        return retVal;
    }

    @Override
    public boolean excludes(String value) {
        return excludes.contains(value);
    }
}
