package logicole.common.datamodels.realpropertysection.lookupdata;

import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum ESectionConditionType {
    GREENPLUS("GREEN +", "GREEN", 100, 100),
    GREEN("GREEN", "GREEN", 93, 99),
    GREENMINUS("GREEN -", "GREEN", 86, 92),
    AMBERPLUS("AMBER +", "AMBER", 75, 85),
    AMBER("AMBER", "AMBER", 65, 74),
    AMBERMINUS("AMBER -", "AMBER", 56, 64),
    REDPLUS("RED +", "RED", 37, 55),
    RED("RED", "RED", 11, 36),
    REDMINUS("RED -", "RED", 0, 10);

    private final String displayText;
    private final String type;
    private final int minIndex;
    private final int maxIndex;

    ESectionConditionType(String displayText, String type, int minIndex, int maxIndex) {
        this.type = type;
        this.displayText = displayText;
        this.minIndex = minIndex;
        this.maxIndex = maxIndex;
    }

    public String getName() { return this.name(); }

    public String getDisplayText() { return this.displayText; }

    public String getType() { return this.type; }

    public int getMinIndex() { return this.minIndex; }

    public int getMaxIndex() { return this.maxIndex; }
}

