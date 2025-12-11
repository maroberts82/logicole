package logicole.servers.spacemanagement.business.conversion.models.tables;

import java.util.ArrayList;
import java.util.List;

public class DxfLType extends DxfTable {
    public String lineTypeName;
    public Integer standardFlagValues;
    public String descriptiveText;
    public Integer alignmentCode;
    public Integer numberOfElements;
    public Double patternLength;
    public List<DxfLTypeElement> elements;

    public DxfLType() {
        elements = new ArrayList<>();
    }
}
