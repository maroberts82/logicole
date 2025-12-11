package logicole.common.datamodels.asset.management;

import java.util.List;
import java.util.stream.Collectors;

public enum EMediumType {
    CD,
    DISKETTES,
    TAPE,
    DVD,
    EMBEDDED,
    OTHER;

    public static List<String> getDisplayTextList() {
        return java.util.Arrays.stream(values())
                .map(v -> v.name())
                .collect(Collectors.toList());
    }
}
