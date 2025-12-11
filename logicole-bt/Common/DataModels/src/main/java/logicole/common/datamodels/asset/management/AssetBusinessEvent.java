package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.Date;

public class AssetBusinessEvent {
    // TODO: Figure out ME data to save in event
    public OrganizationRef customerRef;
    public Date acquisitionDate;
    public MonetaryValue acquisitionCost;
    public TransactionReasonRef transactionReasonRef;
    public AssetLossBusinessEvent assetLossBusinessEvent;
    public AssetTransferBusinessEvent assetTransferBusinessEvent;
    public String remarks;
}
