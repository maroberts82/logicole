package logicole.common.datamodels.asset.management;

import java.util.ArrayList;
import java.util.List;

public class MedicalEquipmentGainDTO {
    public String transactionReasonId;
    public String remarks;
    public List<Asset> assetList = new ArrayList<>();
}
