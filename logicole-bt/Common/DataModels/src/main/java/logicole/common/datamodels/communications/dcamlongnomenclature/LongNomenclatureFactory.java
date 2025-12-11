package logicole.common.datamodels.communications.dcamlongnomenclature;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class LongNomenclatureFactory {

    public LongNomenclatureDocument createLongNomenclatureDocument() {
        return new LongNomenclatureDocument();
    }

    public LongNomenclatureDocument.DocumentHeader createtDocumentHeader() {
        return new LongNomenclatureDocument.DocumentHeader();
    }

    public LongNomenclatureDocument.DocumentHeader.ContentVersion createContentVersion() {
        return new LongNomenclatureDocument.DocumentHeader.ContentVersion();
    }

    public LongNomenclatureDocument.DocumentContent createDocumentContent() {
        return new LongNomenclatureDocument.DocumentContent();
    }

    public LongNomenclatureDocument.DocumentContent.LongNomenclatureList createLongNomenclatureList() {
        return new LongNomenclatureDocument.DocumentContent.LongNomenclatureList();
    }

    public LongNomenclatureDocument.DocumentContent.LongNomenclatureList.LongNomenclatureEntry createLongNomenclatureEntry() {
        return new LongNomenclatureDocument.DocumentContent.LongNomenclatureList.LongNomenclatureEntry();
    }
}