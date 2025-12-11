package logicole.servers.equipment.business;

import logicole.common.datamodels.ehr.equipment.EEquipmentItemDeltaType;
import logicole.common.datamodels.ehr.equipment.EEquipmentItemSiteInfoDeltaType;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.general.util.DateUtil;

import java.util.Date;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EhrUtility {

    public EEquipmentItemDeltaType determineEquipmentItmeDeltaType(EquipmentRecord record,
                                                                   Date lastCatRequestDate) {
        EEquipmentItemDeltaType type = EEquipmentItemDeltaType.ADD;
        if (lastCatRequestDate != null) {

            if (DateUtil.safeDateCompare(lastCatRequestDate, record.ehrAddedDate) < 0) {
                type = EEquipmentItemDeltaType.ADD;
            } else if (DateUtil.safeDateCompare(lastCatRequestDate, record.ehrDeletedDate) < 0) {
                type = EEquipmentItemDeltaType.DELETE;
            } else if (DateUtil.safeDateCompare(lastCatRequestDate, record.ehrModifiedDate) < 0) {
                type = EEquipmentItemDeltaType.UPDATE;
            }
        }
        return type;
    }

    public EEquipmentItemSiteInfoDeltaType determineSiteInfoDeltaType(EquipmentRecord record,
                                                                      Date lastCatRequestDate) {
        EEquipmentItemSiteInfoDeltaType type = EEquipmentItemSiteInfoDeltaType.ADD;
        if (lastCatRequestDate != null) {
            if (DateUtil.safeDateCompare(lastCatRequestDate, record.ehrAddedDate) < 0) {
                type = EEquipmentItemSiteInfoDeltaType.ADD;
            } else if (DateUtil.safeDateCompare(lastCatRequestDate, record.ehrDeletedDate) < 0) {
                type = EEquipmentItemSiteInfoDeltaType.DELETE;
            } else if (DateUtil.safeDateCompare(lastCatRequestDate, record.ehrModifiedDate) < 0){
                type = EEquipmentItemSiteInfoDeltaType.UPDATE;
            }
        }
        return type;
    }
}
