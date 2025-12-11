package logicole.common.datamodels.asset.schedule;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.general.recurrence.Recurrence;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.DmlssRealPropertyFunding;
import logicole.common.datamodels.realproperty.RealPropertyFunding;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Schedule extends PersistedEntity implements IReferencedData {
    public String scheduleIdentifier;
    public Integer dmlssScheduleSerial;
    public String dmlssSafetyRequirementIdentifier;
    public AssetGroupRef assetGroupRef;
    public List<AssetRef> assetRefs = new ArrayList<>();
    public FacilityRef facilityRef;
    public List<SpaceRef> spaceRefs = new ArrayList<>();
    public String otherLocation;
    public MaintenanceProcedureRef maintenanceProcedureRef;
    public boolean isQualityAssuranceRequired;
    public boolean isQualityControlRequired;
    @LcJsonFormatDate
    public Date startDate;
    @LcJsonFormatDate
    public Date endDate;
    public Recurrence recurrence;
    public MonetaryValue estimatedCost;
    public ScheduleBusinessContact scheduleBusinessContact;
    public List<Note> notes = new ArrayList<>();
    public String remarks;
    public String rosterInfoLocation;
    public Review review = new Review();
    public SiteRef siteRef;
    public OrganizationRef managedByOrganizationRef;

    public RealPropertyFunding laborFunding;
    public RealPropertyFunding materialFunding;
    public DmlssRealPropertyFunding dmlssRealPropertyFunding;

    @Override
    @JsonIgnore
    @BsonIgnore
    public ScheduleRef getRef() {
        ScheduleRef ref = new ScheduleRef();
        ref.id = getId();
        ref.scheduleIdentifier = this.scheduleIdentifier;
        return ref;
    }

}
