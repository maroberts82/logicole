package logicole.common.datamodels.communications.pricelookup;

import javax.xml.bind.annotation.XmlRegistry;
import java.util.ArrayList;

@XmlRegistry
public class PriceLookupResponseDocumentFactory {
    public static PriceLookupResponseDocument createPriceLookupResponseDocument() {
        PriceLookupResponseDocument plrd = new PriceLookupResponseDocument();
        plrd.OrderItemResults = new ArrayList<>();
        return plrd;
    }

    public static PriceLookupResponseDocument.OrderItemResult createOrderItemResult() {
        return new PriceLookupResponseDocument.OrderItemResult();
    }
}
