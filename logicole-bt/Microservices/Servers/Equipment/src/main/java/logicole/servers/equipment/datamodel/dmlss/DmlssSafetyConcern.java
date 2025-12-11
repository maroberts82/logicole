package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;

public class DmlssSafetyConcern implements Serializable {
    private static final long serialVersionUID = 1L;
    public String name;
    public boolean required;
    public boolean na;
    public String comments;
}
