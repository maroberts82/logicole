package logicole.common.datamodels.space.cobie.staging;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieFileExport extends PersistedEntity {
    public String exportedBy;
    public String exportedByName;
    public Boolean exportTemplateOnly;
    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public OrganizationRef managedByNodeRef;
    public String exportFileName;
    public FileRef fileRef;
    public String processingStatus;
    public List<String> information = new ArrayList<>();
    public List<String> warnings = new ArrayList<>();
    public List<String> errors = new ArrayList<>();
    public List<String> diagnostics = new ArrayList<>();
}
