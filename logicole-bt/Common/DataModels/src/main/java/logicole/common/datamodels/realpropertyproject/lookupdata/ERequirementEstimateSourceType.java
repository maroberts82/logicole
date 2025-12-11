package logicole.common.datamodels.realpropertyproject.lookupdata;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ERequirementEstimateSourceType {
        ARCHITECTENGINEER("A/E - Identifies the estimate provided by an architect/engineer firm." ),
        INSTALLATIONENGINEER("Installation Engineer - Identifies the estimate provided by Installation Engineer, e.g. PWC, CE, or DPW."),
        LOCAL("Local - Identifies the estimate provided by local appraisal."),
        SMS("SMS - Identifies the estimate provided by the SMS (BUILDER) system.");

        public final String displayText;

        ERequirementEstimateSourceType(String displayText) {
            this.displayText = displayText;
        }

        @JsonValue
        public String getJsonValue() {
            return this.displayText;
        }

}
