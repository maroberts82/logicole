package logicole.common.datamodels.equipment.request;

import java.util.ArrayList;
import java.util.List;

public class FacilityInformation {
    public Float facilityModificationCost;
    public String facilityModifications;
    public List<Utility> utilities = new ArrayList<>();
    public boolean includedCost;
    public boolean isModificationAttachmentRequired;
}
