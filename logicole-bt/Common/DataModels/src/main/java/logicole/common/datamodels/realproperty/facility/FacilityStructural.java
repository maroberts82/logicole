package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.AdaComplianceRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionMaterialRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.HistoricStatusRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class FacilityStructural {
    public String facilityId;
    public ConstructionMaterialRef rpaConstructMaterialRef;
    public ConstructionTypeRef constructionTypeRef;
    public Integer floorsAboveGroundQty;
    public Integer floorsBelowGroundQty;
    @LcJsonFormatDate
    public Date rpaHistoricStatusDate;
    public HistoricStatusRef rpaHistoricStatusRef;
    public AdaComplianceRef adaComplianceRef;
    public Boolean isHandicappedAccessible;
}
