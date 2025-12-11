package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class RequisitionTranslationInfo extends BaseOutboundTranslationInfo {
    public Record125 record125;
    public List<RequisitionTranslationLineItem> lineItems;

    public RequisitionTranslationInfo() {
        lineItems = new ArrayList<>();
    }
}
