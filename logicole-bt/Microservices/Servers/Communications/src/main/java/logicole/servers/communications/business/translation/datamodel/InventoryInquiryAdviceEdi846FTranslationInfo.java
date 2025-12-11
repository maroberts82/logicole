package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class InventoryInquiryAdviceEdi846FTranslationInfo extends BaseOutboundTranslationInfo {
    public Record110 record110;
    public List<Record200> lineItems;

    public InventoryInquiryAdviceEdi846FTranslationInfo() {
        lineItems = new ArrayList<>();
    }
}
