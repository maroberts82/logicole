package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "daascRoute",
        "payload"
})
@XmlRootElement(name = "DaascEnvelope")
public class EquipmentExportDocument {

    @XmlElement(name = "DaascRoute", required = true)
    public DAASCRouteType daascRoute;
    @XmlElement(name = "Payload", required = true)
    public EquipmentExportDocument.Payload payload;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "equipmentExport"
    })
    public static class Payload {

        @XmlElement(name = "EquipmentExport", required = true)
        public EquipmentExportType equipmentExport;
        @XmlAttribute(name = "RemoveEnvelope")
        public Boolean removeEnvelope;
    }
}
