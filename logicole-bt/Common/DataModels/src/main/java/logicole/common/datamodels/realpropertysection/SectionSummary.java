package logicole.common.datamodels.realpropertysection;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.space.FloorRef;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class SectionSummary {
    public String id;
    public String sectionName;
    public String installYear;
    public FacilityRef facilityRef;
    public FacilitySystemRef systemRef;
    public FacilitySubsystemRef subsystemRef;
    public AssemblyCategoryRef assemblyCategoryRef;
    public ComponentSubtypeRef componentSubtypeRef;
    public FloorRef floorRef;
    public Boolean isRecordActive;
    public String facility;
    public String system;
    public String subsystem;
    public String assemblyCategory;
    public Integer rpieCount;
    public Integer sectionConditionIndex;
    public String siteName;
    public List<AssetRef> assetRefList = new ArrayList<>();
}
