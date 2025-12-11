package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "EventType")
@XmlEnum
public enum EventType {

    ABANDONED("ABANDONED"),
    CONSUMED("CONSUMED"),
    @XmlEnumValue("DESTROYED-ACCIDENT")
    DESTROYED_ACCIDENT("DESTROYED-ACCIDENT"),
    @XmlEnumValue("DESTROYED-COMBAT")
    DESTROYED_COMBAT("DESTROYED-COMBAT"),
    DONATED("DONATED"),
    @XmlEnumValue("EXCHANGED-SOLD")
    EXCHANGED_SOLD("EXCHANGED-SOLD"),
    @XmlEnumValue("EXCHANGED-REPAIR")
    EXCHANGED_REPAIR("EXCHANGED-REPAIR"),
    @XmlEnumValue("EXCHANGED-WARRANTY")
    EXCHANGED_WARRANTY("EXCHANGED-WARRANTY"),
    @XmlEnumValue("EXPENDED-NORMAL USE")
    EXPENDED_NORMAL_USE("EXPENDED-NORMAL USE"),
    @XmlEnumValue("EXPENDED-EXPERIMENTAL/TARGET")
    EXPENDED_EXPERIMENTAL_TARGET("EXPENDED-EXPERIMENTAL/TARGET"),
    LEASED("LEASED"),
    LOANED("LOANED"),
    LOST("LOST"),
    REINTRODUCED("REINTRODUCED"),
    RETIRED("RETIRED"),
    SCRAPPED("SCRAPPED"),
    @XmlEnumValue("SOLD-OTHER FEDERAL")
    SOLD_OTHER_FEDERAL("SOLD-OTHER FEDERAL"),
    @XmlEnumValue("SOLD-STATE/LOCAL")
    SOLD_STATE_LOCAL("SOLD-STATE/LOCAL"),
    @XmlEnumValue("SOLD-FOREIGN GOVT")
    SOLD_FOREIGN_GOVT("SOLD-FOREIGN GOVT"),
    @XmlEnumValue("SOLD-NONGOVT")
    SOLD_NONGOVT("SOLD-NONGOVT"),
    @XmlEnumValue("SOLD-HISTORIC")
    SOLD_HISTORIC("SOLD-HISTORIC"),
    STOLEN("STOLEN");
    private final String value;

    EventType(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static EventType fromValue(String v) {
        for (EventType c: EventType.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}