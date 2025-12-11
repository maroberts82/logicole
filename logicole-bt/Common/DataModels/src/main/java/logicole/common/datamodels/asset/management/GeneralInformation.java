package logicole.common.datamodels.asset.management;

import java.util.Date;

public class GeneralInformation {
    public String accountingStatus;
    public String condition;
    public String manufacturerSerial;
    public String nameplateModel;
    public String nameplateModelManufacturer;
    public String ownershipType;

    public boolean isAccountable = false;

    public Date accountingStatusDate;
}