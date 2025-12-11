package logicole.common.datamodels.maintenance.technician;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfile;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TechnicianCreationWrapper {
    public Technician technician;
    public OrganizationRef createdByNodeRef;
    public List<UserProfile> userProfiles = new ArrayList<>();

    public TechnicianCreationWrapper() {
        // No-argument constructor, needed for proper serialization/de-serialization
    }

    public TechnicianCreationWrapper(Technician technician,
                                     OrganizationRef createdByNodeRef,
                                     List<UserProfile> userProfiles) {
        this.technician = technician;
        this.createdByNodeRef = createdByNodeRef;
        this.userProfiles = userProfiles;
    }

}
