package logicole.common.datamodels.abi;

import logicole.common.datamodels.PersistedEntity;

public class SiteEquipment extends PersistedEntity {
    public String siteDodaac;
    public String siteName;
    public Integer meId;
    public String ecn;
    public String guid;
    public String nameplateModel;
    public Integer systemId;
    public String systemType;
    public String accessControlNumber;
    public String networkConnectionType;
    public String networkConnected;
    public String ehrIndicator;
    public Double acquisitionCost;
    public String acquisitionDate;
    public String equipmentManufacturer;
    public String commonModel;
    public String deviceCode;
    public String deviceText;
    public String federalSupplyClass;
    public String deviceClassCode;
    public String deviceClassText;
    public Integer itemSerial;
    public String itemId;
    public String shortItemDescription;
    public String longItemDescription;
    public String nsn;
    public String manufacturer;
    public String commodityClass;
    public String productSeqId;  // This should probably be an integer....
    public Integer preferredProductSeqId;
    public String supplierName;
    public String sosTypeCode;
    public String enterpriseProductIdentifier;
    public String manufacturerCatalogNumber;
}
