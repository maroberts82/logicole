package logicole.common.datamodels.realpropertyproject.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;


public enum  ERequirementProbability {
	SUBCATEGORY_A("Subcategory A"),
	SUBCATEGORY_B("Subcategory B"),
	SUBCATEGORY_C("Subcategory C"),
	SUBCATEGORY_D("Subcategory D");

    public final String code;

	ERequirementProbability(String code) {
		this.code = code;
	}

	@JsonValue
	public String getCode() {
		return this.code;
	}

}
