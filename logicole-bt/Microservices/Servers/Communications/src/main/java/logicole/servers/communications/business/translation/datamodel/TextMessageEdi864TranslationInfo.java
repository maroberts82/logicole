package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class TextMessageEdi864TranslationInfo extends BaseOutboundTranslationInfo {
    public List<TextMessageEdi864LineItem> lineItems;

    public TextMessageEdi864TranslationInfo() {lineItems = new ArrayList<>();}
}