package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12DocumentInfo {

    private ArrayList<X12Segment> x12Segments = null;
    // For reference on the ISA Segment: http://www.lear.com/user_area/extranet_files/lear-93-EDI_ANSI_ASC_X12_Envelope_Structure_3060.pdf
    // For reference on X12 Documents: http://www.dla.mil/HQ/InformationOperations/DLMS/elibrary/Transformats/140_997/
    private String dataElementSeparator = null;
    private String componentElementSeparator = null;
    private String segmentTerminator = null;
    private boolean parsedSuccessfully = false;


    public X12DocumentInfo() {
        x12Segments = new ArrayList<>();
    }

    public X12Segment[] getX12Segments() {
        X12Segment[] x12Segs = new X12Segment[this.x12Segments.size()];
        this.x12Segments.toArray(x12Segs);

        return x12Segs;
    }

    public void setX12Segments(List<X12Segment> x12Items) {
        this.x12Segments.clear();
        this.x12Segments.addAll(x12Items);
    }

    public void addX12Segment(X12Segment segment) {
        this.x12Segments.add(segment);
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

    public String getSegmentTerminator() {
        return segmentTerminator;
    }

    public void setSegmentTerminator(String segmentTerminator) {
        this.segmentTerminator = segmentTerminator;
    }

    public boolean isParsedSuccessfully() {
        return parsedSuccessfully;
    }

    public void setParsedSuccessfully(boolean parsedSuccessfully) {
        this.parsedSuccessfully = parsedSuccessfully;
    }
}
