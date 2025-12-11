package logicole.common.datamodels.realpropertysection;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeRef;
import logicole.common.datamodels.realpropertysection.lookupdata.PaintTypeRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.space.FloorRef;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Section extends PersistedEntity implements IReferencedData {

    // Header..
    public String sectionName;                          // fm_sys_sectin.Section_Nm
    public FacilityRef facilityRef;                     // fm_sys.facility_serial
    public FloorRef floorRef;                           // NEW
    public Integer sectionConditionIndex;               // csci_cond_index_num
    public List<TagRef> tagRefList = new ArrayList<>();

    // System Information...
    public FacilitySystemRef systemRef;                     // fm_sys.fac_system_serial
    public Double systemConditionIndex;                     // fm_sys.sci_sys_cond_index_num
    public MonetaryValue systemReplacementCost;             // fm_sys.sys_replace_cost_amt
    public String externalSystemGuid;                       // fm_sys.system_guid;

    public FacilitySubsystemRef subsystemRef;               // fm_subsys.fac_subsys_serial
    public Double subsystemConditionIndex;                  // fm_subsys.bcci_cond_index_num
    public MonetaryValue subsystemReplacementCost;          // fm_subsys.subsys_replace_cost_amt
    public String externalSubsystemGuid;                    // fm_subsys.component_guid

    // Classification..
    public AssemblyCategoryRef assemblyCategoryRef;         // assemb_cat_serial
    public ComponentSubtypeRef componentSubtypeRef;         // fm_comp_subtype_serial

    // Section Details..
    public Double quantity_1;                       // Section_uom_qty_1
    public EMeasurementUnit measurementUnit_1;      // Section_uom_cd_1
    public Double quantity_2;                       // Section_uom_qty_2
    public EMeasurementUnit measurementUnit_2;      // section_uom_cd_2

    public MonetaryValue sectionReplacementCost;     // replace_cost_amt

    public String installYear;                       // install_year
    public Boolean installYearEstimatedInd;         // install_year_estimate_ind

    public String renewalYear;                      // renewal_year
    public Boolean renewalYearEstimatedInd;         // renewal_year_estimate_ind
    public Integer sectionAge;                      // section_age
    public Integer remainingServiceLife;            // section_life_remaining_qty
    public String externalSystemSectionGuid;        // section_id

    public Integer designLife;                      // design_life_qty
    public Integer designLifeRemaining;             // design_life_remaining_qty
    // Paint...
    public Boolean paintedInd;                      // Section_painted_ind
    public String paintedYear;                      // last_painted_year
    public PaintTypeRef paintTypeRef;               // paint_type_serial
    public Integer remainingPaintLife;              // paint_remain_svc_life_num

    // Comments
    public String comments;                         // section_comments

    // condition...
    public List<SectionCondition> sectionConditionList = new ArrayList<>();

    public List<CustomFieldValue> customFieldValues = new ArrayList<>();

    // work items...
    // TBD

    // asset
    public List<AssetRef> assetRefList = new ArrayList<>();

    // audit..
    @LcJsonFormatDate
    public Date lastAuditDate;                      // validation_dt
    public String lastAuditBy;                      // fm_validator_serial

    // miscellenous..
    public Boolean isRecordActive;              // inactive_ind

    // attachment.
    public List<Attachment> attachments = new ArrayList<>();

    // Notes.           // fm_sys_section_note
    public List<Note> notes = new ArrayList<>();

    // dmlss links
    public String siteDodaac;
    public Integer dmlssSectionSerial;

    public Boolean isLinkedToSMS;

    public OrganizationRef managedByNodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public SectionRef getRef() {
        SectionRef ref = new SectionRef();
        ref.id = getId();
        ref.sectionName = this.sectionName;
        ref.subtype = this.componentSubtypeRef.description;
        ref.installYear = this.installYear;
        return ref;
    }
}
