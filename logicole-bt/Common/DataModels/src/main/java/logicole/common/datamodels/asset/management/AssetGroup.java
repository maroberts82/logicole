package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetGroup extends PersistedEntity implements IReferencedData {
    public String assetGroupName;
    public OrganizationRef managedByNodeRef;
    public FacilityRef facilityRef;

    // TODO not sure these are needed as they are implied by the nomenclatureRef.
    // TODO (cont) going to try this without them and see if I get drummed into submission.
    //    public FacilitySystemRef facilitySystemRef;
    //    public FacilitySubsystemRef facilitySubsystemRef;
    //    public AssemblyCategoryRef assemblyCategoryRef;
    public NomenclatureRef nomenclatureRef;
    public ERiskFactor riskFactor;
    public EQaQcInspectionMethod qaInspectionMethod;
    public EQaQcInspectionMethod qcInspectionMethod;
    public EAssetType assetType;
    public InstallationRef installationRef;
    public SiteRef installationSiteRef;

    @Override
    @JsonIgnore
    @BsonIgnore
    public AssetGroupRef getRef() {
        return new AssetGroupRef(getId(), assetGroupName, riskFactor);
    }

}
