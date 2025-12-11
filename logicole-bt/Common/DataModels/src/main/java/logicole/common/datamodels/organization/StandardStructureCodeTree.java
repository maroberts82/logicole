package logicole.common.datamodels.organization;

import java.util.ArrayList;
import java.util.List;

public class StandardStructureCodeTree {
    public String id;
    public String guid;
    public String type;
    public String code;
    public String nomenclature;
    public List<StandardStructureCodeTree> childNodes = new ArrayList<>();
    public Boolean visible = true;
    public Boolean expanded = true;
    public Boolean checked = false;
}
