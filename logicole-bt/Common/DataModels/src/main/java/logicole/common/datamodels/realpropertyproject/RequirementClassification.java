package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.*;

public class RequirementClassification {

    public String id;
    public RequirementTypeRef typeRef;
    public RequirementCodeRef codeRef;
    public ERequirementClass requirementClass;
    public ERequirementPriority priority;
    public ERequirementProbability probability;
    public ERequirementCriticality criticality;
    public ERequirementHazardSeverity hazardSeverity;
    public RequirementCategoryRef categoryRef;
    public RequirementWorkMethodRef workMethodRef;
    public FacilitySystemRef primarySystemRef;
    public FacilitySubsystemRef primarySubsystemRef;
    public Boolean isFciIndicator;

}
