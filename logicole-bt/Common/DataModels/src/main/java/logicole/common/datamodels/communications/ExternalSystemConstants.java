package logicole.common.datamodels.communications;

public class ExternalSystemConstants {
    private ExternalSystemConstants() {
        throw new IllegalStateException("Utility class");
    }

    public static final String DAAS_EDI_EXTERNAL_SYSTEM = "daas/external/acceptEdi";
    public static final String DAAS_GENERIC_EXTERNAL_SYSTEM = "daas/external/acceptDataFromDaas";
    public static final String DAAS_GENERIC_EDI_EXTERNAL_SYSTEM = "daas/external/acceptEdiDataFromDaas";
    public static final String MAXIMO_EXTERNAL_SYSTEM = "maximo/external";
    public static final String EHR_EXTERNAL_SYSTEM = "ehr/external";
}
