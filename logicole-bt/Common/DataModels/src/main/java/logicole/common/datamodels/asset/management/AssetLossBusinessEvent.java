package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.finance.referencedata.SalesCodeType;

public class AssetLossBusinessEvent {
    public ELossFormNumber formNumber;
    public boolean isTransportationRequired;
    public SalesCodeType receivingAgency;
    public String remarks;
    public String routingIdentifierCode;
}
