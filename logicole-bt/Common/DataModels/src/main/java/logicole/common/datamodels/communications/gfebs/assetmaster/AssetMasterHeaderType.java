package logicole.common.datamodels.communications.gfebs.assetmaster;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AssetMasterHeaderType", propOrder = {
        "suid",
        "fileDateTime",
        "documentCount"
})
public class AssetMasterHeaderType {

    @XmlElement(name = "SUID", required = true)
    public String suid;
    @XmlElement(name = "FileDateTime", required = true)
    @XmlSchemaType(name = "dateTime")
    public String fileDateTime;
    @XmlElement(name = "DocumentCount", required = true)
    @XmlSchemaType(name = "positiveInteger")
    public Integer documentCount;
}