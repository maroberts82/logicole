package logicole.common.datamodels.assemblage;

import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;

public enum EStratificationName {
    ASSEMBLAGE_FDA_QUARANTINE("Assemblage FDA Quarantine", "FDA"),
    ASSEMBLAGE_FDA_TESTING("Assemblage FDA Testing", "FDA"),
    ASSEMBLAGE_REPARABLE("Assemblage Reparable", "REP"),
    ASSEMBLAGE_SERVICEABLE("Assemblage Serviceable", "SER"),
    ASSEMBLAGE_SUSPENDED("Assemblage Suspended", "SUS"),
    ASSEMBLAGE_UNSERVICEABLE("Assemblage Unserviceable", "UNS");

    public final String stratificationName;
    public final String stratificationCode;


    EStratificationName(String stratificationName, String stratificationCode) {
        this.stratificationName = stratificationName;
        this.stratificationCode = stratificationCode;
    }

    public static String getCodeFromName(String stratificationName) {
        for (EStratificationName stratification : EStratificationName.values()) {
            if (!StringUtil.isBlankOrNull(stratification.stratificationName)
                    && stratification.stratificationName.equalsIgnoreCase(stratificationName)) {
                return stratification.stratificationCode;
            }
        }
        throw new ApplicationException("No constant with text " + stratificationName + " found");
    }
}
