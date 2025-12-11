package logicole.common.datamodels.communications.dcamqcalert;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class QCAlertDocumentFactory {

    public QCAlertDocument createQCAlertDocument() {
        return new QCAlertDocument();
    }

    public QCAlertDocument.DocumentContent createDocumentContent() {
        return new QCAlertDocument.DocumentContent();
    }

    public QCAlertDocument.DocumentContent.QCAlerts createQCAlerts() {
        return new QCAlertDocument.DocumentContent.QCAlerts();
    }

    public QCAlertDocument.DocumentHeader createDocumentHeader() {
        return new QCAlertDocument.DocumentHeader();
    }

    public QCAlertDocument.DocumentContent.QCAlerts.QCAlert createQCAlert() {
        return new QCAlertDocument.DocumentContent.QCAlerts.QCAlert();
    }

    public QCAlertDocument.DocumentHeader.ContentVersion createContentVersion() {
        return new QCAlertDocument.DocumentHeader.ContentVersion();
    }
}
