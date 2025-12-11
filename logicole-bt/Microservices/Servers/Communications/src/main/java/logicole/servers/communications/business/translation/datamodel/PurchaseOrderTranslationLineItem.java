package logicole.servers.communications.business.translation.datamodel;

public class PurchaseOrderTranslationLineItem {
    public Record200 record200;
    public Record205 record205;

    public PurchaseOrderTranslationLineItem() {
        record200 = new Record200();
        record205 = new Record205();
    }
}
