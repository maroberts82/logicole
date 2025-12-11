package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class WarehouseInventoryAdjustmentAdviceInfo extends BaseOutboundTranslationInfo {
    public Record125 record125;
    public List<Record225> lineItems;

    public WarehouseInventoryAdjustmentAdviceInfo() {
        this.lineItems = new ArrayList<>();
    }

}
