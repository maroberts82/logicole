package logicole.servers.communications.business;

import logicole.common.datamodels.communications.x12.SeparatorStatusResponse;
import logicole.common.datamodels.communications.x12.X12DataFieldReferenceRecord;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Parser;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.common.datamodels.communications.x12.X12Separator;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.X12DataFieldReferenceCommunicationsDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class X12DocumentManager extends BaseManager {

    @Inject
    private X12DataFieldReferenceCommunicationsDao x12DataFieldReferenceCommunicationsDao;

    public SeparatorStatusResponse splitX12Document(String x12Document, String x12DocumentName) {
        return this.splitX12Document(fixControlCharacters(x12Document).getBytes(), x12DocumentName);
    }

    public SeparatorStatusResponse splitX12Document(byte[] x12Document, String x12DocumentName) {
        X12Separator splitter = new X12Separator();

        return splitter.split(x12Document, x12DocumentName);
    }

    public X12Document parseX12Document(String buffer) {
        X12Parser parser = new X12Parser();
        return parser.parseX12Document(fixControlCharacters(buffer));
    }

    public X12Document createX12Document(String documentName,
                                         String segmentTerminator,
                                         String dataElementSeparator,
                                         String componentElementSeparator) {
        segmentTerminator = fixControlCharacters(segmentTerminator);
        dataElementSeparator = fixControlCharacters(dataElementSeparator);
        componentElementSeparator = fixControlCharacters(componentElementSeparator);
        return createEmptyDocument(documentName, segmentTerminator,
                                               dataElementSeparator,
                                                componentElementSeparator);
    }

    public X12Segment createSegment(String segmentName) {
        X12Segment segment = new X12Segment();
        segment.setSegmentName(segmentName);
        addFieldsToSegment(segment);
        return segment;
    }

    public X12Document createEmptyDocument(String documentName,
                                           String segmentTerminator,
                                           String dataElementSeparator,
                                           String componentElementSeparator) {
        X12Document document = new X12Document();
        document.setSegmentTerminator(segmentTerminator);
        document.setDataElementSeparator(dataElementSeparator);
        document.setComponentElementSeparator(componentElementSeparator);
        document.setDocumentName(documentName);

        return document;
    }

    public void addFieldsToSegment(X12Segment segment) {
        String segmentName = segment.getSegmentName();
        List<X12DataFieldReferenceRecord> dfrList =
                x12DataFieldReferenceCommunicationsDao.getReferencesByParentName(segmentName);
        for (X12DataFieldReferenceRecord dfr : dfrList) {
            // * look up data field here
            segment.setElementValue(segment.getSegmentName(), dfr.fieldIndex, "");
        }
    }

    public String fixControlCharacters(String ediData) {
        String ucode = ediData
                .replaceAll(System.lineSeparator(), "\u0002")
                .replaceAll("\\\\u001[Ff]", "\u001F")
                .replaceAll("\\\\u001[Dd]", "\u001D")
                .replaceAll("\\\\u001[Cc]", "\u001C")
                .replaceAll("\\\\u007[Ee]", "\u007E")
                .replaceAll("\\\\u005[Ee]", "\u005E")
                .replaceAll("\\\\u000[Aa]", System.lineSeparator())
                .replace("\\\\u0002", "\u0002")
                .replace("\\\\u0003", "\u0003")
                .replace("\\u0002", "\u0002")
                .replace("\\u0003", "\u0003")
                .replace("\\u001F", "\u001F")
                .replace("\\u001D", "\u001D")
                .replace("\\u001C", "\u001C")
                .replace("\\u007E", "\u007E")
                .replace("\\u005E", "\u005E")
                .replace("\\u000A", System.lineSeparator());

        return StringUtil.safeEquals(ucode, System.lineSeparator())
                ? ucode : ucode.replace("\\", "");
    }

}
