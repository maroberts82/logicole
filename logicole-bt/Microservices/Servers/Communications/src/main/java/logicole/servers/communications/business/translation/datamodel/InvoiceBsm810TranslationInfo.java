package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class InvoiceBsm810TranslationInfo extends BaseOutboundTranslationInfo {
    public Record125 record125;
    public List<Record225> lineItems;
    public Record235 record235;

    public InvoiceBsm810TranslationInfo() {
        lineItems = new ArrayList<>();
    }
}
