package logicole.common.datamodels.general.search;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ESearchEngine {
	ELASTIC("Elastic"), 
	MONGO("Mongo");

	public final String displayText;

	ESearchEngine(String displayText) {
		this.displayText = displayText;
	}

	@JsonValue
	public String getJsonValue() {
		return this.displayText;
	}
}
