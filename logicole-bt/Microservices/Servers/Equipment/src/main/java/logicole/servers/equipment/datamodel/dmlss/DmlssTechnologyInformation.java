package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DmlssTechnologyInformation implements Serializable {
    private static final long serialVersionUID = 1L;
    public List<DmlssTechnologyRequirements> technologyRequirements = new ArrayList<>();
    public List<DmlssSoftware> software = new ArrayList<>();
}
