package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class ReceivingAcceptanceCertificateWawfTranslationInfo extends BaseOutboundTranslationInfo {
    public Record110 record110;
    public Record125 record125;
    public List<ReceivingAcceptanceCertificateWawfLineItem> lineItems;

    public ReceivingAcceptanceCertificateWawfTranslationInfo() {
        lineItems = new ArrayList<>();
    }
}
