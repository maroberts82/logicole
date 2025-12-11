package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementProgramDesignStatus;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementSource;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementProgramType;

public class RequirementProgram {

    public String id;
    public ERequirementProgramType programType;
    public Boolean isFciIndicator;
    public String engineeringNumber;
    public String designFiscalYear;
    public String programFiscalYear;
    public ERequirementSource requirementSource;
    public String localProjectNumber;
    public String otherLocation;
    public String designStatusExplanation;
    public ERequirementProgramDesignStatus designStatus;
}
