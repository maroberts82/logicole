package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;

public class DmlssTechnologyRequirements implements Serializable {
    private static final long serialVersionUID = 1L;
    public String name;
    public boolean required;
    public boolean available;
    public boolean availableUnknown;
    public boolean na;
    public String comments;
    public String specifications;
}
