package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "SheetTabs")
@XmlEnum
public enum SheetTabs {

    @XmlEnumValue("Instruction")
    INSTRUCTION("Instruction"),
    @XmlEnumValue("Contact")
    CONTACT("Contact"),
    @XmlEnumValue("Facility")
    FACILITY("Facility"),
    @XmlEnumValue("Floor")
    FLOOR("Floor"),
    @XmlEnumValue("Space")
    SPACE("Space"),
    @XmlEnumValue("Zone")
    ZONE("Zone"),
    @XmlEnumValue("Type")
    TYPE("Type"),
    @XmlEnumValue("Component")
    COMPONENT("Component"),
    @XmlEnumValue("System")
    SYSTEM("System"),
    @XmlEnumValue("Spare")
    SPARE("Spare"),
    @XmlEnumValue("Resource")
    RESOURCE("Resource"),
    @XmlEnumValue("Job")
    JOB("Job"),
    @XmlEnumValue("Document")
    DOCUMENT("Document"),
    @XmlEnumValue("Attribute")
    ATTRIBUTE("Attribute"),
    @XmlEnumValue("Coordinate")
    COORDINATE("Coordinate"),
    @XmlEnumValue("Connection")
    CONNECTION("Connection"),
    @XmlEnumValue("Issue")
    ISSUE("Issue"),
    @XmlEnumValue("Picklists")
    PICKLISTS("Picklists"),
    @XmlEnumValue("PickLists")
    PICK_LISTS("PickLists");
    private final String value;

    SheetTabs(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static SheetTabs fromValue(String v) {
        for (SheetTabs c: SheetTabs.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}