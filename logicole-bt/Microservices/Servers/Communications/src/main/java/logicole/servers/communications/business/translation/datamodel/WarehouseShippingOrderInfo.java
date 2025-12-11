package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class WarehouseShippingOrderInfo extends BaseOutboundTranslationInfo {
    public Record110 record110;
    public Record150 record150;
    public List<Record200> lineItems;

    public WarehouseShippingOrderInfo() {
        this.lineItems = new ArrayList<>();
    }

}
