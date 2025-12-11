package logicole.servers.user.business;

import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.ElementRef;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.datamodels.user.FilterRolesFromFeaturesWrapper;
import logicole.common.datamodels.user.NamedItem;
import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.StateRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.FeatureFlagUtil;
import logicole.servers.user.dao.PermissionDao;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Dependent
public class UserUtil {

    @Inject
    public RoleManager roleManager;
    @Inject
    public PermissionDao permissionDao;
    @Inject
    public ILogger logger;
    @Inject
    private FeatureFlagUtil featureFlagUtil;

    public void mapElementsAndStates(UserProfile userProfile, CurrentUser currentUser,
                                     Map<String, FeatureFlag> featureFlagMap) {

        List<Role> roleList = roleManager.getRolesFromRoleRefs(userProfile.roleRefs);
        List<PermissionRef> allPermissions = filterFeatureFromRoles(currentUser, roleList, featureFlagMap);
        if ( !ListUtil.isEmpty(userProfile.assignedPermissions)) {
        	allPermissions.addAll(userProfile.assignedPermissions);
        }
        List<Permission> allowedPermissions = filterFeatureFromPermissions(currentUser, allPermissions, featureFlagMap);
        
        List<StateRef> allStates = allowedPermissions.stream().filter(perm-> !ListUtil.isEmpty(perm.stateRefs)).flatMap(perm -> perm.stateRefs.stream()).distinct().collect(Collectors.toList());
        currentUser.states = filterFeatureFromStates(currentUser, allStates, featureFlagMap);
        List<ElementRef> allElements = allowedPermissions.stream().filter(perm-> !ListUtil.isEmpty(perm.elementRefs)).flatMap(perm -> perm.elementRefs.stream()).distinct().collect(Collectors.toList());
        currentUser.elements = filterFeatureFromElements(currentUser, allElements, featureFlagMap);
    }

    private List<String> getObjectNameAsString(List<? extends NamedItem> namedItems) {

        List<String> names = new ArrayList<>();

        if (namedItems != null) {
            for (NamedItem namedItem : namedItems) {
                names.add(namedItem.getName());
            }
        }
        return names;
    }

    private List<PermissionRef> filterFeatureFromRoles(CurrentUser currentUser, List<Role> roleList,  Map<String, FeatureFlag> featureFlagMap) {
    	List<PermissionRef> allPermissions = new ArrayList<>();
    	
    	String ancestry = currentUser.profile.currentNodeRef.ancestry;
        String userCurrentOrgId = currentUser.profile.currentNodeRef.getId();

        for (Role role : roleList) {
        	if ( !ListUtil.isEmpty(role.assignedPermissions) && featureFlagUtil.hasFeatureFlagApplicable(role.getId(), ancestry, userCurrentOrgId, featureFlagMap, FeatureFlagUtil.ROLE) ) {
        		role.assignedPermissions = null;
        	}
        	
        	if ( !ListUtil.isEmpty(role.assignedPermissions) ) {
        		allPermissions.addAll(role.assignedPermissions);
        	}
        }
        
        return allPermissions;
    }

    public List<Role> filterRolesFromFeatures(FilterRolesFromFeaturesWrapper ffWrapper) {
        List<Role> returnRoleRefs = new ArrayList<>();

        String ancestry = ffWrapper.userProfile.currentNodeRef.ancestry;
        String userCurrentOrgId = ffWrapper.userProfile.currentNodeRef.getId();

        for (Role role : ffWrapper.roleList) {
            if ( !featureFlagUtil.hasFeatureFlagApplicable(role.getId(), ancestry, userCurrentOrgId, ffWrapper.featureFlagMap, FeatureFlagUtil.ROLE) ) {
                returnRoleRefs.add(role);
            }
        }

        return returnRoleRefs;
    }

    public List<Permission> filterFeatureFromPermissions(CurrentUser cupt, List<PermissionRef> aperms,
                                                  Map<String, FeatureFlag> featureFlagMap) {
    	List<Permission> allowedPermissions = new ArrayList<>();

        String ancestry = cupt.profile.currentNodeRef.ancestry;
        String userCurrentOrgId = cupt.profile.currentNodeRef.getId();

        if (aperms != null) {
            for (PermissionRef ref : aperms) {
                if (ref != null && ref.id != null) {
                    Permission po = permissionDao.findById(ref.id);
                    if (po != null && !featureFlagUtil.hasFeatureFlagApplicable(po.getId(), ancestry, userCurrentOrgId, featureFlagMap, FeatureFlagUtil.PERMISSION)) {
                    	allowedPermissions.add(po);
                    }
                }
            }
        }

        return allowedPermissions;
    }
    
    private List<String> filterFeatureFromStates(CurrentUser currentUser, List<StateRef> stateRefList,  Map<String, FeatureFlag> featureFlagMap) {
    	List<String> allowedStates = new ArrayList<>();
    	
    	String ancestry = currentUser.profile.currentNodeRef.ancestry;
        String userCurrentOrgId = currentUser.profile.currentNodeRef.getId();

    	if (Objects.nonNull(stateRefList) && !ListUtil.isEmpty(stateRefList)) {
	        for (StateRef ref : stateRefList) {
	        	if (Objects.nonNull(ref)
                        && !StringUtil.isBlankOrNull(ref.id)
                        && !featureFlagUtil.hasFeatureFlagApplicable(ref.id, ancestry, userCurrentOrgId, featureFlagMap, FeatureFlagUtil.STATE) ) {
	        		allowedStates.add(ref.getName());
	        	}
	        }
    	}
        
        return allowedStates;
    }

    private List<String> filterFeatureFromElements(CurrentUser currentUser, List<ElementRef> elementRefList,  Map<String, FeatureFlag> featureFlagMap) {
    	List<String> allowedElements = new ArrayList<>();
    	
    	String ancestry = currentUser.profile.currentNodeRef.ancestry;
        String userCurrentOrgId = currentUser.profile.currentNodeRef.getId();

    	if (Objects.nonNull(elementRefList) && !ListUtil.isEmpty(elementRefList)) {
	        for (ElementRef ref : elementRefList) {
	        	if (Objects.nonNull(ref)
                        && !StringUtil.isBlankOrNull(ref.id)
                        && !featureFlagUtil.hasFeatureFlagApplicable(ref.id, ancestry, userCurrentOrgId, featureFlagMap, FeatureFlagUtil.ELEMENT) ) {
	        		allowedElements.add(ref.getName());
	        	}
	        }
    	}
        
        return allowedElements;
    }
    
    private List<String> filterFeatureFromEndpoints(CurrentUser currentUser, List<EndpointRef> endpointRefList,  Map<String, FeatureFlag> featureFlagMap) {
    	List<String> allowedStates = new ArrayList<>();
    	
    	String ancestry = currentUser.profile.currentNodeRef.ancestry;
        String userCurrentOrgId = currentUser.profile.currentNodeRef.getId();

    	if (Objects.nonNull(endpointRefList) && !ListUtil.isEmpty(endpointRefList)) {
	        for (EndpointRef ref : endpointRefList) {
	        	if (Objects.nonNull(ref)
                        && !StringUtil.isBlankOrNull(ref.id)
                        && !featureFlagUtil.hasFeatureFlagApplicable(ref.id, ancestry, userCurrentOrgId, featureFlagMap, FeatureFlagUtil.ENDPOINT) ) {
	        		allowedStates.add(ref.businessMethod);
	        	}
	        }
    	}
        
        return allowedStates;
    }
    public List<String> getEffectiveEndpoints(UserProfile userProfile, CurrentUser currentUser,
            Map<String, FeatureFlag> featureFlagMap) {
    	 List<Role> roleList = roleManager.getRolesFromRoleRefs(userProfile.roleRefs);
    	 List<PermissionRef> allPermissions = filterFeatureFromRoles(currentUser, roleList, featureFlagMap);
         List<Permission> allowedPermissions = filterFeatureFromPermissions(currentUser, allPermissions, featureFlagMap);
		 List<EndpointRef> allEndpoints = allowedPermissions.stream().filter(perm-> !ListUtil.isEmpty(perm.endpointRefs)).flatMap(perm-> perm.endpointRefs.stream()).distinct().collect(Collectors.toList());
         return filterFeatureFromEndpoints(currentUser, allEndpoints, featureFlagMap);
    }
   
    public <T, K> void updateMap(Map<T, Boolean> map, List<K> list, boolean active) {
        if (list != null) {
            for (K item : list) {
                if (map.containsKey(item)) {
                    boolean currentAllowed = map.get(item);
                    map.put((T) item, currentAllowed);
                } else {
                    map.put((T) item, active);
                }
            }
        }
    }

    public <T> List<T> getAllowedList(Map<T, Boolean> map) {
        List<T> allowedItems = new ArrayList<>();
        for (Map.Entry<T, Boolean> entry : map.entrySet()) {
            Boolean value = entry.getValue();
            if (Boolean.TRUE.equals(value)) {
                allowedItems.add(entry.getKey());
            }
        }
        return allowedItems;
    }

    public UserProfile removeRoleFromProfile(UserProfile userProfile, String roleId) {
        RoleRef removeMe = null;
        for(RoleRef roleRef: userProfile.roleRefs) {
            if (roleRef.id.equals(roleId)) {
                removeMe = roleRef;
            }
        }
        if (removeMe != null) {
            userProfile.roleRefs.remove(removeMe);
        }

        return userProfile;
    }

}
