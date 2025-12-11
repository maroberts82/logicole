package logicole.common.servers.business;

import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.featureflag.IFeatureFlaggedItem;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.ListUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@ApplicationScoped
public class FeatureFlagUtil {
	public static final String ROLE = "ROLE";
	public static final String PERMISSION = "PERMISSION";
	public static final String STATE = "STATE";
	public static final String ELEMENT = "ELEMENT";
	public static final String ENDPOINT = "ENDPOINT";


    @Inject
    private ILogger logger;
    @Inject
    private RequestData requestData;

    public List<? extends IFeatureFlaggedItem> filterItems(List<? extends IFeatureFlaggedItem> list, String ancestry,
                                                           Map<String, FeatureFlag> featureFlagMap) {
        List<IFeatureFlaggedItem> newList = new ArrayList<>();
        Date today = new Date();

        if (ancestry != null && this.itemsHaveFeatureFlags(list)) {
            for (IFeatureFlaggedItem item : list) {
                FeatureFlagRef ffRef = item.getFeatureFlag();
                if (ffRef == null) {
                    newList.add(item);
                } else {
                    FeatureFlag ff = getFeatureFlag(ffRef.id, featureFlagMap);
                    if (ff != null && isFeatureFlagApplicable(ff, today, ancestry)) {
                        // don't add one
                        this.logger.info("not adding this one: " + item.toString());
                    } else {
                        newList.add(item);
                    }
                }
            }
        } else {
            newList.addAll(list);
        }

        return newList;
    }

    private FeatureFlag getFeatureFlag(String id, Map<String, FeatureFlag> featureFlagMap) {
        FeatureFlag flag = null;
        if (featureFlagMap.containsKey(id)) {
            flag = featureFlagMap.get(id);
        }
        return flag;
    }

    boolean itemsHaveFeatureFlags(List<? extends IFeatureFlaggedItem> list) {
        return list.stream().anyMatch(ff -> (ff).getFeatureFlag() != null);
    }

    public boolean isFeatureFlagApplicable(FeatureFlag ff, Date asOfDate, String refAncestry) {


        boolean isApplicable = false;

        if (refAncestry != null) {
            refAncestry = refAncestry.startsWith(",") ? refAncestry.substring(1) : refAncestry;
            List<String> ancestry = Arrays.asList(refAncestry.split(","));


            isApplicable =
                    isFeatureFlagActive(ff, asOfDate)
                            && requestData.hasCurrentUserRef()
                            && !isOrgExcluded(ff, ancestry)
                            && isOrgIncluded(ff, ancestry);
        }
        return isApplicable;
    }

    boolean isFeatureFlagActive(FeatureFlag ff, Date asOfDate) {
        boolean isActive = false;

        if(ff.isEnabled) {
            if(ff.startDate != null && ff.endDate != null) {
                isActive = ff.startDate.before(asOfDate) && ff.endDate.after(asOfDate);
            } else {
                isActive = true;
            }
        }

        return isActive;
    }

    boolean isOrgExcluded(FeatureFlag ff, List<String> ancestry) {
        boolean isExcluded = false;

        if (!ff.excludeOrganizations.isEmpty()) {
            for (OrganizationRef orgRef : ff.excludeOrganizations) {
                if (ancestry.contains(orgRef.id)) {
                    isExcluded = true;
                    break;
                }
            }
        }
        return isExcluded;
    }

    boolean isOrgIncluded(FeatureFlag ff, List<String> ancestry) {
        boolean isIncluded = false;

        if (ff.includeOrganizations.isEmpty()) {
            isIncluded = true;
        } else {
            for (OrganizationRef orgRef : ff.includeOrganizations) {
                if (ancestry.contains(orgRef.id)) {
                    isIncluded = true;
                    break;
                }
            }
        }
        return isIncluded;
    }

    private boolean isFeatureFlagDisabled(FeatureFlag ff, Date asOfDate) {
    	return  !ff.isEnabled || !isInDateRange(ff, asOfDate);
    }

    private boolean isInDateRange(FeatureFlag ff, Date asOfDate) {
    	return ff.isEnabled && (( ff.startDate == null && ff.endDate == null ) ||
    			(ff.startDate != null && ff.endDate != null &&
    			ff.startDate.before(asOfDate) && ff.endDate.after(asOfDate)));
    }

   private boolean isOrgIncludedWithFeatureEnabled(FeatureFlag ff, String userCurrentOrgId) {
        boolean isIncluded = false;

        if (ff.includeOrganizations.isEmpty()) {
            isIncluded = true;
        } else {
            for (OrganizationRef orgRef : ff.includeOrganizations) {
                if (orgRef.ancestry.contains(userCurrentOrgId)) {
                    isIncluded = true;
                    break;
                }
            }
        }
        return isIncluded;
    }

    private boolean isFeatureFlagApplicableToUser(FeatureFlag ff, Date asOfDate, String refAncestry, String userCurrentOrgId) {
    	boolean isApplicable = false;

    	if (refAncestry != null) {
    		refAncestry = refAncestry.startsWith(",") ? refAncestry.substring(1) : refAncestry;
    		List<String> ancestry = Arrays.asList(refAncestry.split(","));


    		isApplicable = requestData.hasCurrentUserRef() && isInDateRange(ff, asOfDate)
    				&& ( isOrgExcluded(ff, ancestry) || !isOrgIncludedWithFeatureEnabled(ff, userCurrentOrgId));
    	}
    	return isApplicable;
    }
  
    
    public boolean hasFeatureFlagApplicable(String itemId, String ancestry, String userCurrentOrgId, Map<String, FeatureFlag> featureFlagMap, String featureType) {
    	boolean isApplicable = false;
    	if ( Objects.nonNull(featureFlagMap) && !featureFlagMap.isEmpty() ) {
    		Collection<FeatureFlag> featureFlags = featureFlagMap.values();
    		if (Objects.nonNull(featureFlags) && !featureFlags.isEmpty() ) {
    			Date today = new Date();

    			List<? extends ReferenceObject> featureRefList = new ArrayList<>();
    			for( FeatureFlag ff : featureFlags ) {
    				switch(featureType) {
    				case ROLE :
    					featureRefList = ff.roleRefList;
    					break;
    				case PERMISSION :
    					featureRefList = ff.permissionRefList;
    					break;
    				case STATE :
    					featureRefList = ff.stateRefList;
    					break;
    				case ELEMENT :
    					featureRefList = ff.elementRefList;
    					break;
    				case ENDPOINT :
    					featureRefList = ff.endpointRefList;
    					break;
    				default:
    					break;
    				}
    				if ( !ListUtil.isEmpty(featureRefList) && featureRefList.stream().anyMatch(ref -> ref.id.equals(itemId))) {
    					if ( isFeatureFlagDisabled(ff, today )) {
    						isApplicable = true; 
    					}
    					else {
    						isApplicable = isFeatureFlagApplicableToUser(ff, today, ancestry, userCurrentOrgId);
    					}

    					if ( isApplicable ) {
    						break;
    					}
    				}
    			}
    		}
    	}

    	return isApplicable;

    }
}
