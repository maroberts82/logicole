package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DmlssFacilityInformation implements Serializable {
    private static final long serialVersionUID = 1L;
    public Float facilityModificationCost;
    public String facilityModifications;
    public boolean includedCost;
    public List<DmlssUtility> utilities = new ArrayList<>();
}
