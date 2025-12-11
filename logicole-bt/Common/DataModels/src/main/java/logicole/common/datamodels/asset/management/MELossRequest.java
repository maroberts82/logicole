package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.finance.referencedata.SalesCodeType;

import java.util.List;

public class MELossRequest {
    public List<String> ids;
    public TransactionReasonRef transactionReasonRef;
    public ELossFormNumber formNumber;
    public SalesCodeType receivingAgency;
    public Boolean isTransportationRequired;
    public String remarks;
    public String routingIdentifierCode;
}
