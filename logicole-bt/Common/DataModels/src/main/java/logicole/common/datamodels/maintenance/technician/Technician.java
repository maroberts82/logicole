package logicole.common.datamodels.maintenance.technician;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.maintenance.team.MaintenanceTeamRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.user.UserProfileRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Technician extends PersistedEntity implements IReferencedData {

    public String pkiDn;
    public JobClassRef jobClassRef;
    public EEmployeeType employeeType;
    public List<UserProfileRef> userProfileRefs = new ArrayList<>();
    public List<TechnicianNode> technicianNodes = new ArrayList<>();
    public String rankGrade;
    public String title;
    public String email;
    public String workPhoneNumber;
    public String fullName;
    public List<Note> notes = new ArrayList<>();
    public List<MaintenanceTeamRef> maintenanceTeamRefs = new ArrayList<>();

    @Override
    @BsonIgnore
    @JsonIgnore
    public TechnicianRef getRef() {
        TechnicianRef ref = new TechnicianRef();
        ref.id = getId();
        ref.pkiDn = pkiDn;
        ref.fullName = fullName;
        return ref;
    }

}
