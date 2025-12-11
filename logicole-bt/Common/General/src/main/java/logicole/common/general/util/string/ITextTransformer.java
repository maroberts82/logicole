package logicole.common.general.util.string;

public interface ITextTransformer {
    String transform(String originalValue, boolean first);

    String replaceWord(String word);

    boolean excludes(String value);
}
