package logicole.common.datamodels.communications.dcamsubstituteitemlist;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "documentHeader",
        "documentContent"
})
@XmlRootElement(name = "XmlInterfaceDocument")
public class SubstituteItemListDocument {

    @XmlElement(name = "DocumentHeader", required = true)
    public SubstituteItemListDocument.DocumentHeader documentHeader;
    @XmlElement(name = "DocumentContent", required = true)
    public SubstituteItemListDocument.DocumentContent documentContent;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "JMLFDC";


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "substituteList"
    })
    public static class DocumentContent {

        @XmlElement(name = "SubstituteList", required = true)
        public SubstituteItemListDocument.DocumentContent.SubstituteList substituteList;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "substitute"
        })
        public static class SubstituteList {

            @XmlElement(name = "Substitute")
            public List<SubstituteItemListDocument.DocumentContent.SubstituteList.Substitute> substitute;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "productItemNum",
                    "substituteProductItemNum",
                    "substitutePackQty",
                    "primePackQty"
            })
            public static class Substitute {

                @XmlElement(name = "ProductItemNum")
                public String productItemNum;
                @XmlElement(name = "SubstituteProductItemNum")
                public String substituteProductItemNum;
                @XmlElement(name = "SubstitutePackQty")
                public Integer substitutePackQty;
                @XmlElement(name = "PrimePackQty")
                public Integer primePackQty;
            }
        }
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "contentVersion"
    })
    public static class DocumentHeader {

        @XmlElement(name = "ContentVersion", required = true)
        public SubstituteItemListDocument.DocumentHeader.ContentVersion contentVersion;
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
            public String interfaceName = "Substitute";
            @XmlAttribute(name = "interfaceVersionNumber")
            public String interfaceVersionNumber = "1.0";
        }
    }
}