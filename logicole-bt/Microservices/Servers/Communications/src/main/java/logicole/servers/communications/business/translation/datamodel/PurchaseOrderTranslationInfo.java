package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderTranslationInfo extends BaseOutboundTranslationInfo {
    public Record110 record110;
    public Record165 record165;
    public Record170 record170;
    public Record175 record175;
    public List<PurchaseOrderTranslationLineItem> lineItems;

    public PurchaseOrderTranslationInfo() {
        lineItems = new ArrayList<>();
    }
}
