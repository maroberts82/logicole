package logicole.servers.equipment.business;

import logicole.common.datamodels.ehr.equipment.*;
import logicole.common.datamodels.equipment.record.EquipmentRecord;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EquipmentCatalogFactory {


    public EquipmentCatalog buildCatalog(List<EquipmentRecord> eRecs) {
        EquipmentCatalog cat = new EquipmentCatalog();
        cat.equipmentItems = getEquipmentItems(eRecs);
        cat.equipmentCatalogType = EEquipmentCatalogType.EQUIPMENT_COMPLETE;
        return cat;
    }

    List<EquipmentCatalogItem> getEquipmentItems(List<EquipmentRecord> eRecs) {
        List<EquipmentCatalogItem> items = new ArrayList<>();

        EquipmentCatalogItem item = null;

        for (EquipmentRecord rec: eRecs) {
            if (item == null || !item.itemID.equals(rec.itemId)) {
                item = buildItem(rec);
                items.add(item);
            }
            item.siteInfoList.add(buildSiteInfo(rec));
        }

        return items;
    }

    EquipmentItemSiteInfo buildSiteInfo(EquipmentRecord rec) {
        EquipmentItemSiteInfo item = new EquipmentItemSiteInfo();
        item.availableForService = true;
        item.controlNumber = "";
        item.customerAccountId = "";
        item.equipmentSiteDodaac = rec.sourceDodaac;
        item.serialNumber = "";
        item.siteInfoDeltaType = EEquipmentItemSiteInfoDeltaType.ADD;

        return item;
    }

    EquipmentCatalogItem buildItem(EquipmentRecord rec) {
        EquipmentCatalogItem item = new EquipmentCatalogItem();
        item.equipmentDescription = "";
        item.itemID = rec.itemId;
        item.longDescription = "";
        item.manufacturer = rec.meMachineNm;
        item.manufacturerPartNo = ""; //rec.manufMdlSerId.toString();
        item.modelNumber = rec.nameplateModel;
        item.previousItemID = "";
        item.shortDescription = "";
        item.unspscCode = 0;

        return item;
    }
}
