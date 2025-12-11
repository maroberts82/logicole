package logicole.common.datamodels.communications.maximo;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class MaximoDocumentFactory {
    public MaximoDocument createMaximoDocument() {
        return new MaximoDocument();
    }

    public MaximoDocument.WORKREQUEST createMaximoDocumentWorkrequest() {
        return new MaximoDocument.WORKREQUEST();
    }

    public MaximoDocument.DOCINFO createMaximoDocumentDocInfo() {
        return new MaximoDocument.DOCINFO();
    }

    public MaximoDocument.WORKREQUEST.WORKPERFORMED createMaximoDocumentWorkrequestWorkPerformed() {
        return new MaximoDocument.WORKREQUEST.WORKPERFORMED();
    }
}
