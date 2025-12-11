package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCodeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisIdRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.space.lookupdata.SpaceTypeRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class Space extends PersistedEntity implements IReferencedData {
    // Space Header
    public FacilityRef facilityRef;
    public String localName;
    public String identifier;
    public String localNumber;
    public FloorRef floorRef;
    public Boolean isRecordActive;

    // Space Classification
    public SpaceTypeRef currentSpaceTypeRef;
    public String currentCode;
    public SpaceTypeRef designSpaceTypeRef;
    public String designCode;
    public DmisIdRef dmisIdRef;

    // Zone
    public List<ZoneRef> zoneRefs = new ArrayList<>();

    // Space Cleaning Requirement
    public RoomCleaningRequirement cleaningReq;

    // Space Additional
    public Boolean isVacant;
    public String signageName;
    public List<TagRef> tagRefList = new ArrayList<>();

    // Space Audit
    @LcJsonFormatDate
    public Date lastAuditDate;
    public String lastAuditBy;

    // Space measurement
    public RoomMeasurement measurement;

    // Communications...
    public List<RoomPhone> phones = new ArrayList<>();
    public List<RoomDataDrop> dataDrops = new ArrayList<>();

    // Attributes...
    public List<RoomAttribute> attributes = new ArrayList<>();

    // Hazards...
    public List<RoomHazard> hazards = new ArrayList<>();

    // Occupants.
    public List<RoomOccupancy> occupants = new ArrayList<>();

    public List<CustomFieldValue> customFieldValues = new ArrayList<>();

    public List<Attachment> attachments = new ArrayList<>();
    public List<Note> notes = new ArrayList<>();

    public String siteDodaac;
    public Integer dmlssRoomSerial;
    
    public CategoryCodeRef categoryCodeRef;
    
    public SiteRef siteRef;

    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public SpaceRef getRef() {
        SpaceRef ref = new SpaceRef();
        ref.id = getId();
        ref.identifier = identifier;
        ref.localName = localName;
        return ref;
    }
}
