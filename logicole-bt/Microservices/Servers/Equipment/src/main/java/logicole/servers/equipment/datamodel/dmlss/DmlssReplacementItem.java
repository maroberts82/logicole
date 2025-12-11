package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;

public class DmlssReplacementItem implements Serializable {
    private static final long serialVersionUID = 1L;
    public String ecn;
    public String name;
    public String lifeExpectancy;
    public String condition;
    public String disposal;
    public String comment;
    public String acquisitionDate;
    public String dupEcnEqpmtReqstId;
}
