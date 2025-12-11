package logicole.common.general.util;

import java.util.Map;

public interface ITextTransformer {
    String transform(String originalValue, boolean first);

    String replaceWord(String word);

    boolean excludes(String value);
}
