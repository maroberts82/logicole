package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.asset.classification.*;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import java.util.Date;

public class AssetSummary {
    public String id;
    public String identifier;
    public EAssetType assetType;
    public Boolean isActive;
    public Boolean isLinkedToSMS;
    public FacilitySystemRef facilitySystemRef;
    public FacilitySubsystemRef facilitySubsystemRef;
    public AssemblyCategoryRef assemblyCategoryRef;
    public NomenclatureRef nomenclatureRef;
    public FacilityRef facilityRef;
    public String roomNumber;
    public String roomName;
    public String otherLocation;
    public AssetRef assetRef;
    public AssetGroupRef assetGroupRef;
    public Date installDate;
}
