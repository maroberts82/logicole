package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DmlssSafetyInformation implements Serializable {
    private static final long serialVersionUID = 1L;
    public List<DmlssEnvironmentalConcern> environmentalConcerns = new ArrayList<>();
    public List<DmlssSafetyConcern> safetyConcerns = new ArrayList<>();
}
