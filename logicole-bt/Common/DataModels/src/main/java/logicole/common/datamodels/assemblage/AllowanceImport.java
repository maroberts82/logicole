package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AllowanceImport extends PersistedEntity {
    public boolean formatError = false;
    public String id;
    public String serialReference;
    public String assemblage;
    public String description;
    public String identifier;
    public String increment;
    public String type;
    public Date publishedDate;
    public String associatedOrganization;
    public String subAssemblage;
    public String fileName;
    public String processingStatus;
    public String uploadedBy;
    public List<String> errors = new ArrayList<>();
}


