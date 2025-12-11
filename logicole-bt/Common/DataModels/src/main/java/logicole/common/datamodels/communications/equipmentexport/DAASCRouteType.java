package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DAASCRouteType", propOrder = {
        "sender",
        "senderType",
        "receiver",
        "receiverType",
        "applicationSender",
        "applicationReceiver",
        "document"
})
public class DAASCRouteType {

    @XmlElement(name = "Sender", required = true)
    public String sender;
    @XmlElement(name = "SenderType", required = true)
    public String senderType;
    @XmlElement(name = "Receiver", required = true)
    public String receiver;
    @XmlElement(name = "ReceiverType", required = true)
    public String receiverType;
    @XmlElement(name = "ApplicationSender")
    public String applicationSender;
    @XmlElement(name = "ApplicationReceiver")
    public String applicationReceiver;
    @XmlElement(name = "Document")
    public String document;
}
