package logicole.common.datamodels.communications.dcamsubstituteitemlist;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class SubstituteItemListFactory {

    public SubstituteItemListDocument createSubstituteItemListDocument() {
        return new SubstituteItemListDocument();
    }

    public SubstituteItemListDocument.DocumentContent createDocumentContent() {
        return new SubstituteItemListDocument.DocumentContent();
    }

    public SubstituteItemListDocument.DocumentContent.SubstituteList createSubstituteList() {
        return new SubstituteItemListDocument.DocumentContent.SubstituteList();
    }

    public SubstituteItemListDocument.DocumentHeader createDocumentHeader() {
        return new SubstituteItemListDocument.DocumentHeader();
    }

    public SubstituteItemListDocument.DocumentContent.SubstituteList.Substitute createSubstitute() {
        return new SubstituteItemListDocument.DocumentContent.SubstituteList.Substitute();
    }

    public SubstituteItemListDocument.DocumentHeader.ContentVersion createDocumentHeaderContentVersion() {
        return new SubstituteItemListDocument.DocumentHeader.ContentVersion();
    }
}