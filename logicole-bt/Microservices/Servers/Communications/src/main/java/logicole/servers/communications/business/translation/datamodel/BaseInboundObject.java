package logicole.servers.communications.business.translation.datamodel;

import java.util.Date;

public abstract class BaseInboundObject {
    public String documentIdentifierCode;
    public String senderGLN;
    public String receiverGLN;
    public String creationDateString;
    public Date creationDate;
    public String creationTime;
    public String usage;
    public String buyerGLN;
    public String sellerGLN;
    public String detailDocumentIdCode;   // used by the 517 and other transactions to hold the LQ02 when the LQ01 is "0"
}