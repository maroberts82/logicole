package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class MedsurgePrimeVendorEdi830TranslationInfo extends BaseOutboundTranslationInfo {
    public Record110 record110;
    public List<MedsurgePrimeVendorEdi830LineItem> lineItems;

    public MedsurgePrimeVendorEdi830TranslationInfo() {
        lineItems = new ArrayList<>();
    }
}
