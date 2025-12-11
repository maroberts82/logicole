package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PotentialExcessItemLoc {
    public String itemLocationId;   //  Not an _id!
    public StorageLocationRef locationRef;
    public List<PotentialExcessItemStorage> itemStorage = new ArrayList();
}
