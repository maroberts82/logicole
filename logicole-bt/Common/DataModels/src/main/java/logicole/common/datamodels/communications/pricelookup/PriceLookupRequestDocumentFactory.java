package logicole.common.datamodels.communications.pricelookup;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class PriceLookupRequestDocumentFactory {
    public PriceLookupRequestDocument createPriceLookupDocument() {
        return new PriceLookupRequestDocument();
    }

    public PriceLookupRequestDocument.OrderItem createOrderItem() {
        return new PriceLookupRequestDocument.OrderItem();
    }
}
