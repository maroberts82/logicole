package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class CreditDebitAdjustmentEdi812TranslationInfo extends BaseOutboundTranslationInfo {
    public Record110 record110;
    public List<CreditDebitAdjustmentEdi812LineItem> lineItems;

    public CreditDebitAdjustmentEdi812TranslationInfo() {
        lineItems = new ArrayList<>();
    }
}
