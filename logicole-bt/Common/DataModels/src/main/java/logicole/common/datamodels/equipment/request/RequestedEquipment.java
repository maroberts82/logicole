package logicole.common.datamodels.equipment.request;

import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristicsRef;

public class RequestedEquipment {
    public String catalogId;
    public String description;
    public boolean isFoundInCatalog;
    public String manufacturer;
    public String model;
    public String nomenclature;
    public String deviceCode;
    public String otherSystemRequired;
    public Float unitCost;
    public MinimumEssentialCharacteristicsRef mecRef;
    public String characteristics;
    public boolean isDeviceCodeLinkedToMec;
    public boolean isPrimaryProduct;

    // Only needed for items in the products array
    public String catalogShortItemDesc;
}
