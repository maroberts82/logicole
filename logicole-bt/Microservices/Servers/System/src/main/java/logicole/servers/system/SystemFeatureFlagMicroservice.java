package logicole.servers.system;

import logicole.apis.system.ISystemFeatureFlagMicroserviceApi;
import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.user.ElementRef;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.StateRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.system.business.SystemFeatureFlagManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class SystemFeatureFlagMicroservice extends Microservice<SystemFeatureFlagManager> implements ISystemFeatureFlagMicroserviceApi {

    /*
    This class needs to implement all of the API methods because it is controlling which microservice gets the call
     */

    @Inject
    private SystemFeatureFlagManager systemFeatureFlagManager;

    public SystemFeatureFlagMicroservice() {
        super("System Feature Flag");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = systemFeatureFlagManager;
    }

    @Override
    public List<FeatureFlag> getActiveFeatureFlags() {
        return manager.getActiveFeatureFlags();
    }

    @Override
    public List<FeatureFlag> getAllFeatureFlags() {
        return manager.findAll();
    }

    @Override
    public FeatureFlag getFeatureFlagById(String id) {
        return manager.findById(id);
    }

    @Override
    public FeatureFlag updateFeatureFlag(FeatureFlag featureFlag) {
        return manager.update(featureFlag);
    }

    @Override
    public void deleteFeatureFlag(FeatureFlag featureFlag) {
        manager.delete(featureFlag);
    }

    @Override
    public FeatureFlag createFeatureFlag(FeatureFlag featureFlag) {
        return manager.insert(featureFlag);
    }

    @Override
    public Boolean isFeatureFlagActive(String name) {
        return manager.isActive(name);
    }

    @Override
    public boolean checkIfUserRequestFeatureFlagIsActive(String ancestry) {
        return manager.checkIfUserRequestFeatureFlagIsActive(ancestry);
    }

    @Override
    public FeatureFlag updateIncludeOrganizations(FeatureFlag featureFlag) {
        return manager.updateIncludeOrganizations(featureFlag);
    }

    @Override
    public FeatureFlag updateExcludeOrganizations(FeatureFlag featureFlag) {
        return manager.updateExcludeOrganizations(featureFlag);
    }

	@Override
	public Integer updateRoleRef(RoleRef roleRef, EDataReferenceEventType dataReferenceEventType) {
		return manager.updateRoleRef(roleRef, dataReferenceEventType);
	}

	@Override
	public Integer updatePermissionRef(PermissionRef permissionRef, EDataReferenceEventType dataReferenceEventType) {
		return manager.updatePermissionRef(permissionRef, dataReferenceEventType);
	}

	@Override
	public Integer updateStateRef(StateRef stateRef, EDataReferenceEventType dataReferenceEventType) {
		return manager.updateStateRef(stateRef, dataReferenceEventType);
	}

	@Override
	public Integer updateElementRef(ElementRef elementRef, EDataReferenceEventType dataReferenceEventType) {
		return manager.updateElementRef(elementRef, dataReferenceEventType);
	}

	@Override
	public Integer updateEndpointRef(EndpointRef endpointRef, EDataReferenceEventType dataReferenceEventType) {
		return manager.updateEndpointRef(endpointRef, dataReferenceEventType);
	}

    @Override
    public FeatureFlag getActiveFeatureFlagByName(String featureFlagName, String ancestry) {
        return manager.getActiveFeatureFlagByName(featureFlagName, ancestry);
    }
}
