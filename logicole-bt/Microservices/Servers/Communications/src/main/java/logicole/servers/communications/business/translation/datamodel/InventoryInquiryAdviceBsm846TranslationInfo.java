package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class InventoryInquiryAdviceBsm846TranslationInfo extends BaseOutboundTranslationInfo {
    public Record125 record125;
    public List<Record225> lineItems;

    public InventoryInquiryAdviceBsm846TranslationInfo() {
        lineItems = new ArrayList<>();
    }
}