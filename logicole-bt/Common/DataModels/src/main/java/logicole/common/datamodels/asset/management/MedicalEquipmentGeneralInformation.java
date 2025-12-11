package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.FundCodeRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class MedicalEquipmentGeneralInformation {
    public Boolean isAccountable;
    public Boolean isMaintenanceRequired;

    public Integer lifeExpectancyYearsQty;

    public String condition; // prob be enum or ref eventually
    public String contractPurchaseOrderNumber;
    public String manufacturerSerial;
    public String nameplateManufacturer;
    public String nameplateModelNumber;
    public String ownershipType; // prob be enum or ref eventually
    public String receivedFromDocumentNumber;

    public CommodityCodeRef commodityCodeRef = new CommodityCodeRef();
    public EAccountingStatus accountingStatus;
    public FundCodeRef acquisitionFundCodeRef = new FundCodeRef();
    public ManufacturerRef manufacturerRef = new ManufacturerRef();


    @LcJsonFormatDate
    public Date accountingStatusDate;
    @LcJsonFormatDate
    public Date returnDate;





}
