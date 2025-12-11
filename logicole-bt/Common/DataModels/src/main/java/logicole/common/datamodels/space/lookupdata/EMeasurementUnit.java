package logicole.common.datamodels.space.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EMeasurementUnit {
	CF("CF - Cubic Feet"),
	CM("CM - Cubic Meter"),
	CY("CY - Cubic Yard"),
	FT("FT - Feet"),
	IN("IN - Inch"),
	ME("ML - Meter"),
	LF("LF - Linear Feet"),
	NS("NS - Net Square Feet"),
	TC("TC - Total Cubic Feet"),
	SF("SF - Square Feet"),
	EA("EA - Each"),
	SM("SM - Square Meter"),
	AMP("AMP - Ampere"),
	CFM("CFM - Cubic Foot/Minute"),
	FTL("FTL - Flights"),
	KV("KV - Kilovolt"),
	KVA("KVA - Kilovolt Amperes"),
	LM("LM - Linear Meter"),
	MB("MB - Millions of British Thermal Units"),
	MBH("MBH - Thousand BTU per Hour"),
	MV("MV - Megavolt Amphere"),
	NAA("N/A - Not Applicable"),
	NA("NA - Nanoampere"),
	STP("STP - Standard Temperature & Pressure"),
	TH("TH - TONS PER HOUR (CAPACITY)"),
	TON("TON - Ton"),
	TR("TR-TON, REFRIGERATION"),
	NONE("");

    public final String displayText;

    EMeasurementUnit(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }
}
