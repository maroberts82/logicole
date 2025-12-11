package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;

public class RealPropertyAsset {
    public BusinessContactRef manufacturerBusinessContactRef;
    public String catalogNumber;
    public String modelNumber;
    public String rpssEngineeringId;
    public String rpssSerial; // TODO does this exist in DMLSS?
    public String serialNumber;
    public Boolean isLinkedToSMS;
}
