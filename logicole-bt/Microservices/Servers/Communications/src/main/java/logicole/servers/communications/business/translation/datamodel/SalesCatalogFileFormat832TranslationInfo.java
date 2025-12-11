package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class SalesCatalogFileFormat832TranslationInfo extends BaseOutboundTranslationInfo {
    public Record130 record130;
    public List<SalesCatalogFileFormat832LineItem> lineItems;

    public SalesCatalogFileFormat832TranslationInfo()  {
        lineItems = new ArrayList<>();
    }
}
