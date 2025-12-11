package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class AdvanceShipNoticeEdi856TranslationInfo extends BaseOutboundTranslationInfo {
    public Record125 record125;
    public List<OrderStatusInquiryEdi869LineItem> lineItems;

    public AdvanceShipNoticeEdi856TranslationInfo() {
        lineItems = new ArrayList<>();
    }
}
