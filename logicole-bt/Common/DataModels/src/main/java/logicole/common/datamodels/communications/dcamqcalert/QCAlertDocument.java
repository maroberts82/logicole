package logicole.common.datamodels.communications.dcamqcalert;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "documentHeader",
        "documentContent"
})
@XmlRootElement(name = "XmlInterfaceDocument")
public class QCAlertDocument {

    @XmlElement(name = "DocumentHeader", required = true)
    public QCAlertDocument.DocumentHeader documentHeader;
    @XmlElement(name = "DocumentContent", required = true)
    public QCAlertDocument.DocumentContent documentContent;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "JMLFDC";


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "qcAlerts"
    })
    public static class DocumentContent {

        @XmlElement(name = "QCAlerts", required = true)
        public QCAlertDocument.DocumentContent.QCAlerts qcAlerts;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "qcAlert"
        })
        public static class QCAlerts {

            @XmlElement(name = "QCAlert")
            public List<QCAlertDocument.DocumentContent.QCAlerts.QCAlert> qcAlert;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "productItemNum",
                    "messageNum",
                    "message"
            })
            public static class QCAlert {

                @XmlElement(name = "ProductItemNum")
                public String productItemNum;
                @XmlElement(name = "MessageNum")
                public String messageNum;
                @XmlElement(name = "Message", required = true)
                public String message;
            }
        }
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "contentVersion"
    })
    public static class DocumentHeader {

        @XmlElement(name = "ContentVersion", required = true)
        public QCAlertDocument.DocumentHeader.ContentVersion contentVersion;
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
            public String interfaceName = "QCAlert";
            @XmlAttribute(name = "interfaceVersionNumber")
            public String interfaceVersionNumber = "1.0";
        }
    }
}
