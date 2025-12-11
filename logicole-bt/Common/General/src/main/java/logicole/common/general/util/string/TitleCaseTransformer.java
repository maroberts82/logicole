package logicole.common.general.util.string;

import java.util.List;
import java.util.Map;

public class TitleCaseTransformer implements ITextTransformer {

    private List<String> excludes;
    private Map<String, String> replacementValues;

    public TitleCaseTransformer(List<String> excludes, Map<String, String> replacementValues) {
        this.excludes = excludes;
        this.replacementValues = replacementValues;
    }

    @Override
    public String transform(String originalValue, boolean first) {
        String retVal = originalValue;
        if (originalValue != null && originalValue.length() > 0) {
            retVal = originalValue.substring(0, 1).toUpperCase() + originalValue.substring(1).toLowerCase();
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
