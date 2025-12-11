
package logicole.servers.system.dao;

import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.user.ElementRef;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.StateRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import javax.enterprise.context.Dependent;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;

@Dependent
public class FeatureFlagDao extends BaseSystemDao<FeatureFlag> {

    private static final String DBNAME = "dmlesSystem";
    private static final String COLLECTION_NAME = "FeatureFlag";
    private static final boolean ALLOW_DELETE = true;
    
    private static final String ROLE_REF_ELEMENTS = "roleRefList.$[element]";
    private static final String ROLE_REFS_ID = "roleRefList.id";
    private static final String PERMISSION_REF_ELEMENTS = "permissionRefList.$[element]";
    private static final String PERMISSION_REFS_ID = "permissionRefList.id";
    private static final String STATE_REF_ELEMENTS = "stateRefList.$[element]";
    private static final String STATE_REFS_ID = "stateRefList.id";
    private static final String ELEMENT_REF_ELEMENTS = "elementRefList.$[element]";
    private static final String ELEMENT_REFS_ID = "elementRefList.id";
    private static final String ENDPOINT_REF_ELEMENTS = "endpointRefList.$[element]";
    private static final String ENDPOINT_REFS_ID = "endpointRefList.id";

    public FeatureFlagDao() {
        super(FeatureFlag.class, COLLECTION_NAME, FeatureFlagRef.class, ALLOW_DELETE);
    }

    public List<FeatureFlag> getActiveFeatureFlags() {
        Query<FeatureFlag> query = this.getActiveQuery(null);
        List<FeatureFlag> flags = query.asList();
        return flags;
    }

    public List<FeatureFlag> findBySubSystem(String subSystem) {
        Query<FeatureFlag> query = getQuery();
        query.field("subSystem").equal(subSystem);

        return query.asList();
    }


    public FeatureFlag findByName(String featureFlagName) {
        Query<FeatureFlag> query = getQuery();
        query.field("name").equal(featureFlagName);

        return query.get();
    }

    public Boolean isFeatureFlagActive(String featureFlagName) {
        Query<FeatureFlag> query = getQuery();
        query.field("name").equal(featureFlagName);
        query = this.getActiveQuery(query);

        return query.get() != null;
    }

    private Query<FeatureFlag> getActiveQuery(Query<FeatureFlag> query) {
        Date currentDate = new Date();
        if (query == null) {
            query = getQuery();
        }
        query.field("isEnabled").equal(true);
        query.or(
                query.field("startDate").doesNotExist(),
                query.field("startDate").lessThanOrEqual(currentDate)
        );
        query.or(
                query.field("endDate").doesNotExist(),
                query.field("endDate").greaterThan(currentDate)
        );
        return query;

    }

    public int updateRoleRef(RoleRef roleRef, EDataReferenceEventType dataReferenceEventType) {
        Query<FeatureFlag> roleRefQuery = getQuery();
        roleRefQuery.criteria(ROLE_REFS_ID).equal(roleRef.id);
        UpdateOperations<FeatureFlag> roleRefOps = getDatabaseOperation();
        if ( EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
        	roleRefOps.set(ROLE_REF_ELEMENTS, null);

        } else {
        	roleRefOps.set(ROLE_REF_ELEMENTS, roleRef);
        }

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", roleRef.id)));

        return update(roleRefQuery, roleRefOps, updateOptions);
    }
   
    public int updatePermissionRef(PermissionRef permissionRef, EDataReferenceEventType dataReferenceEventType) {
        Query<FeatureFlag> permissionRefQuery = getQuery();
        permissionRefQuery.criteria(PERMISSION_REFS_ID).equal(permissionRef.id);
        UpdateOperations<FeatureFlag> permissionRefOps = getDatabaseOperation();
        if ( EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            permissionRefOps.set(PERMISSION_REF_ELEMENTS, null);

        } else {
            permissionRefOps.set(PERMISSION_REF_ELEMENTS, permissionRef);
        }

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", permissionRef.id)));

        return update(permissionRefQuery, permissionRefOps, updateOptions);
    }

    public int updateStateRef(StateRef stateRef, EDataReferenceEventType dataReferenceEventType) {
        Query<FeatureFlag> stateRefQuery = getQuery();
        stateRefQuery.criteria(STATE_REFS_ID).equal(stateRef.id);
        UpdateOperations<FeatureFlag> stateRefOps = getDatabaseOperation();
        if ( EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            stateRefOps.set(STATE_REF_ELEMENTS, null);

        } else {
            stateRefOps.set(STATE_REF_ELEMENTS, stateRef);
        }

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", stateRef.id)));

        return update(stateRefQuery, stateRefOps, updateOptions);
    }

    public int updateElementRef(ElementRef elementRef, EDataReferenceEventType dataReferenceEventType) {
        Query<FeatureFlag> elementRefQuery = getQuery();
        elementRefQuery.criteria(ELEMENT_REFS_ID).equal(elementRef.id);
        UpdateOperations<FeatureFlag> elementRefOps = getDatabaseOperation();
        if ( EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            elementRefOps.set(ELEMENT_REF_ELEMENTS, null);

        } else {
            elementRefOps.set(ELEMENT_REF_ELEMENTS, elementRef);
        }

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", elementRef.id)));

        return update(elementRefQuery, elementRefOps, updateOptions);
    }

    public int updateEndpointRef(EndpointRef endpointRef, EDataReferenceEventType dataReferenceEventType) {
        Query<FeatureFlag> endpointRefQuery = getQuery();
        endpointRefQuery.criteria(ENDPOINT_REFS_ID).equal(endpointRef.id);
        UpdateOperations<FeatureFlag> endpointRefOps = getDatabaseOperation();
        if ( EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            endpointRefOps.set(ENDPOINT_REF_ELEMENTS, null);

        } else {
            endpointRefOps.set(ENDPOINT_REF_ELEMENTS, endpointRef);
        }

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", endpointRef.id)));

        return update(endpointRefQuery, endpointRefOps, updateOptions);
    }

}
