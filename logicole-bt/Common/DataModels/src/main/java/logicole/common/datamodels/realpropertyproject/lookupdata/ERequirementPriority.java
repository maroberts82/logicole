package logicole.common.datamodels.realpropertyproject.lookupdata;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonValue;


public enum  ERequirementPriority {
	PRIORITY_1("1 (< 1 YR)"), 
	PRIORITY_2("2 (1-2 YRS)"), 
	PRIORITY_3("3 (2-5 YRS)"), 
	PRIORITY_4("4 (5-10 YRS)"), 
	PRIORITY_5("5 (10+ YRS)"); 

    private static final Map<String, ERequirementPriority> MAP = Stream.of(ERequirementPriority.values()).collect(Collectors.toMap(ERequirementPriority::getCode, Function.identity()));

    public final String code;

	ERequirementPriority(String code) {
		this.code = code;
	}

	@JsonValue
	public String getCode() {
		return this.code;
	}
}
