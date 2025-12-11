package logicole.common.datamodels.realpropertyproject.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;


public enum  ERequirementSource {
	BUSINESSINITIATIVE("Business Initiative - Identifies a condition or capability deficiency related to accomplishing mission or business plan."),
	LIFECYCLE("Life Cycle - Identifies a facility, system or component where a deficiency is identified as the result of life-cycle management."),
	LOCAL("Local - Identification of a condition or capability deficiency by the local authority having jurisdiction."),
	TECHNICALASSESSMENT("Technical Assessment - Identifies deficiencies of a facility, system or component based on a condition assessment.");

    public final String code;

	ERequirementSource(String code) {
		this.code = code;
	}

	@JsonValue
	public String getCode() {
		return this.code;
	}

}
