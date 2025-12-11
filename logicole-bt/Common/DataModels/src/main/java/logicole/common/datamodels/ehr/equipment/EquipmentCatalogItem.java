package logicole.common.datamodels.ehr.equipment;

import java.util.ArrayList;
import java.util.List;

public class EquipmentCatalogItem {
    public String itemID;
    public String previousItemID;
    public String longDescription;
    public String shortDescription;
    public String equipmentDescription;
    public String manufacturer;
    public String manufacturerPartNo;
    public String modelNumber;
    public Integer unspscCode;
    public String deviceCode;
    public String deviceClassCode;
    public String deviceClassText;
    public EEquipmentItemDeltaType deltaType;
    public List<EquipmentItemSiteInfo> siteInfoList = new ArrayList<>();

}
