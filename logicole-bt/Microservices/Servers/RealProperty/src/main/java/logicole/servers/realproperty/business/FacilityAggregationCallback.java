package logicole.servers.realproperty.business;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import logicole.common.datamodels.general.search.FieldNameValue;
import logicole.common.datamodels.general.search.ISearchTextCallback;
import logicole.common.datamodels.realproperty.facility.FCMarketInfo;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;

public class FacilityAggregationCallback implements ISearchTextCallback {
	List<FCMarketInfo> markets = null;
	
	public FacilityAggregationCallback(List<FCMarketInfo> markets) {
		this.markets =  markets;
	}
	
	@Override
	public List<FieldNameValue> onBuildingTextSearchForWord(String searchWord) {
	    List<FieldNameValue> additionalFields = null;
        if (Objects.nonNull(searchWord) && !ListUtil.isEmpty(markets)) {
            String modifiedSearchText = getMarketOrgId(searchWord);
            if ( !StringUtil.isEmptyOrNull(modifiedSearchText) ) {
                additionalFields = new ArrayList<>();
                FieldNameValue fnv = new FieldNameValue();
                fnv.fieldName = "managedByNodeRef.ancestry";
                fnv.value = modifiedSearchText;
                additionalFields.add(fnv);
            }
        }
        return additionalFields;
	}
	
	private String getMarketOrgId(String searchWord) {
		StringBuilder marketIds = new StringBuilder();
		String regex = "(?i).*" + searchWord + ".*";
		for(FCMarketInfo market : markets ) {
			if ( market.name.matches(regex) ||
				 (market.facilitiesEnterpriseRegion != null && market.facilitiesEnterpriseRegion.matches(regex)) ) {
				marketIds.append(market.orgId + "|") ;
			}
		}
		
		if ( marketIds.length() > 1) {
			return marketIds.substring(0, marketIds.length()-1);
		}
		else {
			return marketIds.toString();
		}
	}

}
