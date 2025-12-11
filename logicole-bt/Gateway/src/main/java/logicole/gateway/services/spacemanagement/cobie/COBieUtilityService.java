package logicole.gateway.services.spacemanagement.cobie;

import java.util.ArrayList;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import logicole.common.datamodels.asset.management.AcquisitionInformation;
import logicole.common.datamodels.asset.management.AdditionalInformation;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetProduct;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.AuditInformation;
import logicole.common.datamodels.asset.management.ConditionInformation;
import logicole.common.datamodels.asset.management.ERiskFactor;
import logicole.common.datamodels.asset.management.Features;
import logicole.common.datamodels.asset.management.Identification;
import logicole.common.datamodels.asset.management.LocationInformation;
import logicole.common.datamodels.asset.management.MaintenanceInformation;
import logicole.common.datamodels.asset.management.RealPropertyAsset;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.RoomMeasurement;
import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.general.logging.ILogger;
import logicole.gateway.services.asset.AssetService;

@ApplicationScoped
public class COBieUtilityService {
    @Inject
    private AssetService assetService;

    @Inject
    protected ILogger logger;

    public Asset createAsset(FacilityRef facilityRef, SiteRef siteRef, InstallationRef installationRef) {
        Asset asset = new Asset();
        asset.assetProduct = new AssetProduct();
        asset.acquisitionInformation = new AcquisitionInformation();
        asset.conditionInformation = new ConditionInformation();
        asset.identification = new Identification();
        asset.spaceRefList = new ArrayList<>();
        asset.assetGroupRef = new AssetGroupRef();
        asset.realPropertyAsset = new RealPropertyAsset();
        asset.features = new Features();
        asset.maintenanceInformation = new MaintenanceInformation();
        asset.auditInformation = new AuditInformation();
        asset.additionalInformation = new AdditionalInformation();
        asset.additionalInformation.riskFactor = ERiskFactor.CAT_4;
        asset.locationInformation = new LocationInformation();
        asset.locationInformation.facilityRef = facilityRef;  // assetService.saveAsset will fill managedByNodeRef
        asset.locationInformation.installationSiteRef = siteRef;
        asset.locationInformation.installationRef = installationRef;
        asset.locationInformation.spaceRef = new SpaceRef();
        asset.locationInformation.zoneRef = new ZoneRef();
        asset.parentAssetRef = new AssetRef();
        return asset;
    }

    public Space createSpace(FacilityRef facilityRef, SiteRef siteRef) {
        Space space = new Space();

        space.isRecordActive = true;
        space.siteRef = siteRef;
        space.facilityRef = facilityRef;

        space.measurement = new RoomMeasurement();
        space.occupants = new ArrayList<>();
        space.attributes = new ArrayList<>();
        space.hazards = new ArrayList<>();
        space.phones = new ArrayList<>();
        space.dataDrops = new ArrayList<>();
        return space;
    }

    public String createExceptionErrorMessage(Exception ex) {
        StringBuilder buffer = new StringBuilder();
        buffer.append(ex.getClass().getName());
        buffer.append(" error '");
        buffer.append(ex.getMessage());
        buffer.append("'. ");
        StackTraceElement[] trace = ex.getStackTrace();
        buffer.append("Location:\r\n");
        int frameIndex = 0;
        boolean lookingForLogicoleFrame = true;

        while (lookingForLogicoleFrame) {
            String fullClassName = trace[frameIndex].getClassName();
            String className = fullClassName;
            if (className.contains(".")) {
                String[] parts = className.split("\\.");
                className = parts[parts.length - 1];
            }
            buffer.append("  ");
            buffer.append(className);
            buffer.append(", Method: ");
            buffer.append(trace[frameIndex].getMethodName());
            buffer.append(", Line #");
            buffer.append(trace[frameIndex].getLineNumber());
            if ((fullClassName.contains("logicole")) && (frameIndex > 4)){
                lookingForLogicoleFrame = false;
            } else {
                buffer.append("\r\n");
                frameIndex++;
                if (frameIndex >= trace.length) {
                    lookingForLogicoleFrame = false;
                }
            }
        }
        return buffer.toString();
    }
}
