package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NodeImportStatus {
    @LcJsonFormatDate
    public Date uploadDate;
    public String importedBy;
    public List<String> nodeStatuses = new ArrayList<>();
}