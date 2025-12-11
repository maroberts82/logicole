package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.classification.SoftwareNomenclatureRef;
import logicole.common.datamodels.organization.OrganizationRef;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicalEquipmentSoftware extends PersistedEntity {
    public OrganizationRef managedByNodeRef;
    public OrganizationRef ownedByNodeRef;
    public SoftwareCompanyRef softwareCompanyRef; // collection?
    public SoftwareNomenclatureRef softwareNomenclatureRef;
    public String version;
    public ESoftwareType softwareType; // collection or enum?
    public OperatingSystemRef operatingSystemRef; // collection?
    public String literatureTitle;
    public String literatureLocation;
    public List<SoftwareLicense> licenses = new ArrayList<>();
    public List<Note> notes = new ArrayList<>();
    public Boolean isActive;
}
