package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class OrderStatusInquiryEdi869TranslationInfo extends BaseOutboundTranslationInfo {
    public Record125 record125;
    public List<OrderStatusInquiryEdi869LineItem> lineItems;

    public OrderStatusInquiryEdi869TranslationInfo() {
        lineItems = new ArrayList<>();
    }

}
