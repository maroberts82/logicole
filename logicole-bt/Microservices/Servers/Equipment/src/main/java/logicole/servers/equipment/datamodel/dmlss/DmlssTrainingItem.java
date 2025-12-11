package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;

public class DmlssTrainingItem implements Serializable {
    private static final long serialVersionUID = 1L;
    public String trainees;
    public Integer people;
    public boolean includedCost;
    public String location;
    public Float registrationCost;
    public Float travelCost;
    public Float perDiem;
    public Integer days;
    public Float total;
    public String comments;
}
