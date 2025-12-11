package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
// TODO: Drop the Enum later..
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectPriority;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectCodeRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectTypeRef;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class ProjectClassification {
    public List<ProjectTypeRef> typeRefList;
    public List<ProjectTypeRef> rpirTypeRefList;
    public List<ProjectCodeRef> codeRefList;
    public EProjectPriority priority;       // TODO: Needs to be dropped.
    public String designFiscalYear;
    public String workFiscalYear;
    public String workOrderNumber;
}
