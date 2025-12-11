package logicole.servers.communications.business.translation.datamodel;

import java.util.ArrayList;
import java.util.List;

public class ReceivingAcceptanceCertificateEdi861TranslationInfo extends BaseOutboundTranslationInfo {
    public Record110 record110;
    public List<Record200> lineItems;

    public ReceivingAcceptanceCertificateEdi861TranslationInfo() {
        lineItems = new ArrayList<>();
    }
}
