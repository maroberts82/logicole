package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieFileImport extends PersistedEntity {
    public String importedBy;
    public String importedByName;
    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public OrganizationRef managedByNodeRef;
    public FileRef fileRef;
    public String processingStatus;
    public List<String> information = new ArrayList<>();
    public List<String> warnings = new ArrayList<>();
    public List<String> errors = new ArrayList<>();
    public List<String> diagnostics = new ArrayList<>();
}
