package logicole.servers.system.business;

import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.user.ElementRef;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.StateRef;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.FeatureFlagUtil;
import logicole.servers.system.dao.FeatureFlagDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class SystemFeatureFlagManager extends BaseManager {

    private static final String HIDE_USER_REQUEST_FEATURE_FLAG_ID = "5f74cfd74c9f9f3fc57bb10e";

    @Inject
    private FeatureFlagDao featureFlagDao;

    @Inject
    private FeatureFlagUtil featureFlagUtil;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  featureFlagDao;
    }

    public List<FeatureFlag> getActiveFeatureFlags() {
        return featureFlagDao.getActiveFeatureFlags();
    }

    public List<FeatureFlag> findAll() {
        return featureFlagDao.findAll();
    }

    public FeatureFlag findById(String id) {
        return featureFlagDao.findById(id);
    }

    public FeatureFlag insert(FeatureFlag featureFlag) {
        return featureFlagDao.insert(featureFlag);
    }

    public FeatureFlag update(FeatureFlag featureFlag) {
        return featureFlagDao.update(featureFlag);
    }

    public void delete(FeatureFlag featureFlag) {
        featureFlagDao.delete(featureFlag);
    }

    public boolean isActive(String featureFlagName){
        return featureFlagDao.isFeatureFlagActive(featureFlagName);
    }

    public boolean checkIfUserRequestFeatureFlagIsActive(String ancestry) {
        FeatureFlag userRequestFeatureFlag = featureFlagDao.findById(HIDE_USER_REQUEST_FEATURE_FLAG_ID);
        Date today = new Date();

        return userRequestFeatureFlag != null
                && featureFlagUtil.isFeatureFlagApplicable(userRequestFeatureFlag, today, ancestry);
    }

    public FeatureFlag updateIncludeOrganizations(FeatureFlag featureFlag) {
        FeatureFlag fromDB = featureFlagDao.findById(featureFlag.getId());
        fromDB.includeOrganizations = featureFlag.includeOrganizations;
        return featureFlagDao.update(fromDB);
    }

    public FeatureFlag updateExcludeOrganizations(FeatureFlag featureFlag) {
        FeatureFlag fromDB = featureFlagDao.findById(featureFlag.getId());
        fromDB.excludeOrganizations = featureFlag.excludeOrganizations;
        return featureFlagDao.update(fromDB);
    }
    
    public int updateRoleRef(RoleRef roleRef, EDataReferenceEventType dataReferenceEventType) {
    	return featureFlagDao.updateRoleRef(roleRef, dataReferenceEventType);
    }

    public int updatePermissionRef(PermissionRef permissionRef, EDataReferenceEventType dataReferenceEventType) {
    	return featureFlagDao.updatePermissionRef(permissionRef, dataReferenceEventType);
    }
	
    public int updateStateRef(StateRef stateRef, EDataReferenceEventType dataReferenceEventType) {
    	return featureFlagDao.updateStateRef(stateRef, dataReferenceEventType);
    }
    
    public int updateElementRef(ElementRef elementRef, EDataReferenceEventType dataReferenceEventType) {
    	return featureFlagDao.updateElementRef(elementRef, dataReferenceEventType);
    }

    public int updateEndpointRef(EndpointRef endpointRef, EDataReferenceEventType dataReferenceEventType) {
    	return featureFlagDao.updateEndpointRef(endpointRef, dataReferenceEventType);
    }

    public FeatureFlag getActiveFeatureFlagByName(String featureFlagName, String ancestry) {
        Date today = new Date();
        FeatureFlag featureFlag = featureFlagDao.findByName(featureFlagName);
        if (Objects.nonNull(featureFlag) && featureFlagUtil.isFeatureFlagApplicable(featureFlag, today, ancestry)) {
            return  featureFlag;
        } else {
            return null;
        }

    }
	
}
