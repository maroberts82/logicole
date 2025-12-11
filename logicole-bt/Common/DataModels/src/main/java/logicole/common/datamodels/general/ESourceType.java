package logicole.common.datamodels.general;

public enum ESourceType {
     DPV("PrimeVendor"),
     GSA("GeneralServicesAdministration"),
     BPA("BlanketPurchaseAgreement"),
     DBP("DLABlanketPurchaseAgreement"),
     NON("NonContracted"),
     CON("Contracted"),
     ECA("ElectronicCatalog"),
     CAI("CAIMSOS"),
     LOG("Logistics"),
     EXT("External"),
     RPV("ReachbackPrimeVendor"),
     VPV("VeteransAdminPrimeVendor");


    public final String displayText;

    ESourceType(String displayText) {
        this.displayText = displayText;
    }

}
