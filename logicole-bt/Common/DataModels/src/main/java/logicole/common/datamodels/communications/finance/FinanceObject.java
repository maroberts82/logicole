package logicole.common.datamodels.communications.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FinanceObject {
    public String dataElementSeparator;
    public String componentElementSeparator;
    public String segmentTerminator;
    public String docType;
    public String systemId;
    public Boolean isBsm;
    public Boolean isSap;
    public String milServiceId;
    public String senderTypeId;
    public String senderId;
    public String partnerTypeId;
    public String partnerId;
    public Integer controlNumber;
    public String testIndicator;
    public String senderAppId;
    public String partnerAppId;
    public Date transactionDate;
    public Date currentFiscalYear;
    public String supplementalAddress;
    public String blockNumber;
    public String batchTotal;
    public String recordCount;
    public String lcViewNodeId;

    public List<FinanceObjectLineItem> financeObjectLineItems = new ArrayList<>();
}
