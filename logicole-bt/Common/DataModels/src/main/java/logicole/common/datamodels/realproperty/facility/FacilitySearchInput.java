package logicole.common.datamodels.realproperty.facility;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.organization.Organization;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilitySearchInput {
	public SearchInput searchInput;
	public List<FCMarketInfo> markets = new ArrayList<>();
	
	public FacilitySearchInput() {}
	
	public FacilitySearchInput(SearchInput searchInput, List<Organization> marketList) {
		this.searchInput = searchInput;
		for ( Organization market : marketList) {
			markets.add(new FCMarketInfo(market));
		}
	}
	
}
