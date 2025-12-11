package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.MonetaryValue;

import java.util.Date;

public class AcquisitionInformation {
    public String vendorContactId;          // BusinessContactRef.id
    public MonetaryValue replacementCost;
    public Date acquisitionDate; // TODO is this in DMLSS?
    public MonetaryValue acquisitionCost;
    public MonetaryValue accumulatedDepreciation;
    public String purchaseOrderNumber;
    public String contractPoc;              // BusinessContact.contacts[i].contactId
    public Warranty warranty = new Warranty();
}
