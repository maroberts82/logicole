package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class MaterialDueInAndReceiptTranslationInfo extends BaseOutboundTranslationInfo {
    public Record125 record125;
    public List<MaterialDueinAndReceiptEdi527LineItem> lineItems;

    public MaterialDueInAndReceiptTranslationInfo()  {
        lineItems = new ArrayList<>();
    }
}
