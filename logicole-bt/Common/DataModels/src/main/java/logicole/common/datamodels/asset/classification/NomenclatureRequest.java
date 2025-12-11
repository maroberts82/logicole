package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.asset.management.ERiskLevel;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NomenclatureRequest extends BaseClassificationEntity {
    public String nomenclatureCode;
    public String nomenclatureText;
    public String accountabilityCode;
    public String accountabilityDescription;
    public Boolean isMaintenanceRequired;
    public Integer lifeExpectancyYearsQty;
    public ERiskLevel riskLevel;
    public String deviceDefinition;
    public NomenclatureClassNameRef nomenclatureClassNameRef;
    public List<SpecialtyRef> specialtyRefs;
}
