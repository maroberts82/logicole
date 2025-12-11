package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectFundSummary {
	public static final String CURRENT_WORKING_ESTIMATE  = "Current Working Estimate";
	public static final String COMMITTED  = "Committed Amount";
	public static final String OBLIGATED  = "Obligated Amount";
	public static final String DESIGN_CONTRACT  = "Design Contract";
	public static final String CONSTRUCTION_CONTRACT  = "Construction Contract";
	public static final String CHANGE_ORDER_TOTAL  = "Change Order Total";

    public String type;
    public MonetaryValue amount = new MonetaryValue(0);;
}
