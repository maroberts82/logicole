package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ArchiveOrganization extends PersistedEntity {
    public String name;
    public String identifier;
    public Date archivedDate;
    public OrganizationRef managedByNodeRef = new OrganizationRef();
}
