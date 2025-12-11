package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class GeneralRequestResponseOrConfEDI814TranslationInfo extends BaseOutboundTranslationInfo {
    public Record110 record110;
    public List<Record200> lineItems;

    public GeneralRequestResponseOrConfEDI814TranslationInfo() {
        lineItems = new ArrayList<>();
    }
}
