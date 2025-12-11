package logicole.common.datamodels.communications.gfebs.obligation;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class ObligationFactory {

    public ObligationDocumentType createObligationDocumentType() {
        return new ObligationDocumentType();
    }

    public ObligationDocument createObligationDocument() {
        return new ObligationDocument();
    }

    public ObligationHeader createObligationHeader() {
        return new ObligationHeader();
    }

    public ObligationDetail createObligationDetail() {
        return new ObligationDetail();
    }
}
