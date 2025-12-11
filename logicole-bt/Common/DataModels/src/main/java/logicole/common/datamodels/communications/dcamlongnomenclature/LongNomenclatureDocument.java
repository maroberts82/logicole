package logicole.common.datamodels.communications.dcamlongnomenclature;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "documentHeader",
        "documentContent"
})
@XmlRootElement(name = "XmlInterfaceDocument")
public class LongNomenclatureDocument {

    @XmlElement(name = "DocumentHeader", required = true)
    public LongNomenclatureDocument.DocumentHeader documentHeader;
    @XmlElement(name = "DocumentContent", required = true)
    public LongNomenclatureDocument.DocumentContent documentContent;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "JMLFDC";


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "longNomenclatureList"
    })
    public static class DocumentContent {

        @XmlElement(name = "LongNomenclatureList", required = true)
        public LongNomenclatureDocument.DocumentContent.LongNomenclatureList longNomenclatureList;

        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "longNomenclatureEntry"
        })
        public static class LongNomenclatureList {

            @XmlElement(name = "LongNomenclatureEntry")
            public List<LongNomenclatureDocument.DocumentContent.LongNomenclatureList.LongNomenclatureEntry> longNomenclatureEntry;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "productItemNum",
                    "longNomenclature"
            })
            public static class LongNomenclatureEntry {

                @XmlElement(name = "ProductItemNum")
                public String productItemNum;
                @XmlElement(name = "LongNomenclature", required = true)
                public String longNomenclature;
            }
        }
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "contentVersion"
    })
    public static class DocumentHeader {

        @XmlElement(name = "ContentVersion", required = true)
        public LongNomenclatureDocument.DocumentHeader.ContentVersion contentVersion;
        @XmlAttribute(name = "interfaceVersionNumber")
        public String interfaceVersionNumber = "1.0";


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "value"
        })
        public static class ContentVersion {

            @XmlValue
            public String value;
            @XmlAttribute(name = "interfaceName")
            public String interfaceName = "LongNomenclature";
            @XmlAttribute(name = "interfaceVersionNumber")
            public String interfaceVersionNumber = "1.0";
        }
    }
}