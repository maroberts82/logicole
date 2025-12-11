package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12Document {

    // For reference on the ISA Segment: http://www.lear.com/user_area/extranet_files/lear-93-EDI_ANSI_ASC_X12_Envelope_Structure_3060.pdf
    // For reference on X12 Documents: http://www.dla.mil/HQ/InformationOperations/DLMS/elibrary/Transformats/140_997/

    private String documentName;
    private String parsedDocumentBuffer;
    private String segmentTerminator;
    private String dataElementSeparator;
    private String componentElementSeparator;
    private List<X12Segment> segments;

    public X12Document() {
        segments = new ArrayList<>();
    }

    public X12Document(X12DocumentInfo docInfo) {
        this();
        this.segmentTerminator = docInfo.getSegmentTerminator();
        this.dataElementSeparator = docInfo.getDataElementSeparator();
        this.componentElementSeparator = docInfo.getComponentElementSeparator();
    }

    public String getDocumentName() { return documentName; }

    public void setDocumentName(String documentName) { this.documentName = documentName; }

    public String getParsedDocumentBuffer() {
        return parsedDocumentBuffer;
    }

    public void setParsedDocumentBuffer(String parsedDocumentBuffer) {
        this.parsedDocumentBuffer = parsedDocumentBuffer;
    }

    public String getSegmentTerminator() {
        return segmentTerminator;
    }

    public void setSegmentTerminator(String segmentTerminator) {
        this.segmentTerminator = segmentTerminator;
    }

    public String getDataElementSeparator() {
        return dataElementSeparator;
    }

    public void setDataElementSeparator(String dataElementSeparator) {
        this.dataElementSeparator = dataElementSeparator;
    }

    public String getComponentElementSeparator() {
        return componentElementSeparator;
    }

    public void setComponentElementSeparator(String componentElementSeparator) {
        this.componentElementSeparator = componentElementSeparator;
    }

    public List<X12Segment> getSegments() {
        return segments;
    }

    public void addSegment(X12Segment segment) {
        if (segment.getElementCount() > 0) {
            this.segments.add(segment);
        }
    }

    public List<X12Segment> findSegmentsBySegmentId(String segmentId) {
        List<X12Segment> foundSegments = new ArrayList<>();
        for (X12Segment segment : this.getSegments()) {
            if (segment.getSegmentName().equals(segmentId)) {
                foundSegments.add(segment);
            }
        }
        return foundSegments;
    }

    public boolean containsSegment(String segmentId) {
        boolean containsSegment = false;
        for (X12Segment segment : this.getSegments()) {
            if (segment.getSegmentName().equals(segmentId)) {
                containsSegment = true;
                break;
            }
        }
        return containsSegment;
    }

    public String getCurrentDocumentBuffer() {
        List<String> segmentBufferList = new ArrayList<>();
        for (X12Segment segment: segments) {
            String buffer = segment.getCurrentSegmentBuffer(this.dataElementSeparator, this.componentElementSeparator);
            segmentBufferList.add(buffer);
        }

        return String.join(this.segmentTerminator, segmentBufferList) + this.segmentTerminator;
    }
}
