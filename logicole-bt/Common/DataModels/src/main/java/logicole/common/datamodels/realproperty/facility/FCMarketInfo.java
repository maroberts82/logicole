package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import logicole.common.datamodels.organization.Organization;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FCMarketInfo {
	public String orgId;
	public String name;
	public String facilitiesEnterpriseRegion;
	
	public FCMarketInfo() {}
	
	public FCMarketInfo(Organization market) {
		this.orgId = market.getId();
		this.name = market.getName();
		this.facilitiesEnterpriseRegion = market.facilitiesEnterpriseRegion;
	}
	
}
