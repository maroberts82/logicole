package logicole.common.datamodels.communications.pricelookup;

import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;

public class PlwsTransmitResponseWrapper {
    public WebServiceClientLogRecord logRecord;
    public PriceLookupResponseDocument responseDocument;
    public String exceptionMessage;

    public PlwsTransmitResponseWrapper () {
        logRecord = new WebServiceClientLogRecord();
        responseDocument = PriceLookupResponseDocumentFactory.createPriceLookupResponseDocument();
    }
}
