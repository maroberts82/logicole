package logicole.common.datamodels.communications.gfebs.acknowledgement;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class AcknowledgementFactory {

    public AcknowledgementDocument createAcknowledgementDocument() {
        return new AcknowledgementDocument();
    }

    public AcknowledgementHeader createAcknowledgementHeader() {
        return new AcknowledgementHeader();
    }

    public AcknowledgementDetail createAcknowledgementDetail() {
        return new AcknowledgementDetail();
    }
}