package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.organization.OrganizationRef;

import java.util.List;

public class METransferRequest {
    public List<String> ids;
    public TransactionReasonRef transactionReasonRef;
    public OrganizationRef organizationRef;
    public OrganizationRef customerRef;
}
