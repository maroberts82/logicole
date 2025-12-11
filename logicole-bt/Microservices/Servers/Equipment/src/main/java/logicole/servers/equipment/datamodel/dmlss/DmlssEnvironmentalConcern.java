package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;

public class DmlssEnvironmentalConcern implements Serializable {
    private static final long serialVersionUID = 1L;
    public String name;
    public boolean generates;
    public boolean uses;
    public boolean na;
    public String comments;
}
