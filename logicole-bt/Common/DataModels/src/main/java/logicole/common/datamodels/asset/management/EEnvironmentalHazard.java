package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public enum EEnvironmentalHazard {
    ASBESTOS("Asbestos"),
    BIO_MEDICAL("Bio-Medical"),
    BURN_HAZARD("Burn Hazard"),
    COMPRESSED_GAS("Compressed Gas"),
    CONFINED_SPACE("Confined Space"),
    FALL("Fall"),
    FLAMMABLE("Flammable"),
    FUEL_STORAGE("Fuel Storage"),
    HAZARDOUS_MATERIAL("Hazardous Material"),
    HIGH_PRESSURE_PIPING("High Pressure Piping"),
    HIGH_VOLTAGE("High Voltage"),
    LEAD_PAINT("Lead Paint"),
    LOW_HANGING_OBJECTS("Low Hanging Objects"),
    MAGNETIC("Magnetic"),
    MECHANICAL_MOVING_PARTS("Mechanical/Moving Parts"),
    NOISE("Noise"),
    OTHER("Other"),
    PCBS("Polychlorinated Biphenyls (PCBS)"),
    RADIATION("Radiation"),
    REFRIGERANT("Refrigerant"),
    REGULATED_MEDICAL_WASTE("Regulated Medical Waste"),
    STRUCTURAL_INTEGRITY("Structural Integrity");

    private static List<String> displayTextList = null;

    public final String displayText;

    EEnvironmentalHazard(String displayText) {
        this.displayText = displayText;
    }

    @JsonValue
    public String getJsonValue() {
        return displayText;
    }

    public static List<String> getDisplayTextList() {
        if (displayTextList == null) {
            displayTextList = java.util.Arrays.stream(values())
                                              .map(v -> v.displayText)
                                              .collect(Collectors.toList());
        }
        return displayTextList;
    }
    
    //TODO: From Tom:  Once the getHazardsConstantNames method in this class is removed, this can also be removed.
    public static EEnvironmentalHazard fromString(String friendlyName) {
        for (EEnvironmentalHazard eField : EEnvironmentalHazard.values()) {
            if (eField.displayText.equalsIgnoreCase(friendlyName)) {
                return eField;
            }
        }
        throw new IllegalArgumentException("No constant with text " + friendlyName + " found");
    }
    

    //TODO: From Tom: This is a very inefficient method.  Probably should be removed completely as we should be dealing with enum constants... not "friendly names".
    public static List<String> getHazardsConstantNames(String[] friendlyNamedHazards){
        List<String> hazardsSelected = new ArrayList<>();
        for(String hazard : friendlyNamedHazards){
            EEnvironmentalHazard eEnvironmentalHazard = EEnvironmentalHazard.fromString(hazard);
            hazardsSelected.add(eEnvironmentalHazard.name());
        }
        return hazardsSelected;
    }
    
}
