package logicole.common.datamodels.maintenance.team;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenanceTeam extends PersistedEntity implements IReferencedData {

    public String name;
    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public MaintenanceTeamRef getRef() {
        MaintenanceTeamRef ref = new MaintenanceTeamRef();
        ref.id = getId();
        ref.name = name;
        return ref;
    }

}
