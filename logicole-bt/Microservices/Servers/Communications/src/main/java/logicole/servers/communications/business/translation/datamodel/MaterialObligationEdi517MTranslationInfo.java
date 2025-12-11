package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class MaterialObligationEdi517MTranslationInfo extends BaseOutboundTranslationInfo {
    public Record125 record125;
    public List<MaterialObligationEdi517MLineItem> lineItems;

    public MaterialObligationEdi517MTranslationInfo()  {
        lineItems = new ArrayList<>();
    }
}