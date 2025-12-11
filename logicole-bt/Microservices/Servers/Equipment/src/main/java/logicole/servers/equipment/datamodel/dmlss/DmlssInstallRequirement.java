package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;

public class DmlssInstallRequirement implements Serializable {
    private static final long serialVersionUID = 1L;
    public String description;
    public Float cost;
    public Boolean includedCost;
}
