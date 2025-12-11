package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.EdiConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12Separator {
    private String inboundX12DocumentName;
    private String x12DocumentType;
    private HashMap<String, String> x12DocumentBuffers = new HashMap<>();
    private HashMap<String, X12Document> x12Documents = new HashMap<>();

    private int stSegmentCount = 0;
    private int gsSegmentCount = 0;
    private int geSegmentCount = 0;
    private int ge01Count = 0;
    private int indexOfFirstGsSegment = 0;
    private List<X12Segment> geAl = new ArrayList<>();
    private X12Segment isaSegment = null;
    private X12Segment gsSegment = null;
    private X12Segment ieaSegment = null;
    private X12Segment[] geSegments = null;

    private SeparatorStatusResponse separatorStatusResponse = new SeparatorStatusResponse();

    public SeparatorStatusResponse split(byte[] x12Document, String x12DocumentName) {
        int separatorCount;

        this.inboundX12DocumentName = x12DocumentName;

        X12Parser x12 = new X12Parser();
        X12DocumentInfo docInfo = x12.load(x12Document);
        X12Segment[] x12Segments = docInfo.getX12Segments();

        if (null == x12Segments || x12Segments.length == 0) {
            separatorCount = ESeparatorErrorCode.UNABLE_TO_PARSE_INPUT.returnCode;
        }
        else {
            separatorCount = performSplit(docInfo, x12Segments);
        }

        this.separatorStatusResponse.separatorCount = separatorCount;
        this.separatorStatusResponse.x12DocumentBuffers = this.x12DocumentBuffers;
        this.separatorStatusResponse.x12Documents = this.x12Documents;
        this.separatorStatusResponse.x12DocumentType = this.x12DocumentType;
        this.separatorStatusResponse.inboundX12DocumentBaseName = x12DocumentName;

        return this.separatorStatusResponse;
    }

    private int performSplit(X12DocumentInfo docInfo, X12Segment[] x12Segments) {
        int numberOfFiles = 0;

        if (null != x12Segments) {
            initializeSegmentCounts(x12Segments);

            if (this.isaSegment.getParsedSegmentBuffer().length() != EdiConstants.SEGMENT_TERMINATOR_POSITION) {
                numberOfFiles = ESeparatorErrorCode.INVALID_ISA_SEGMENT.returnCode;
            } else {

                geSegments = geAl.toArray(new X12Segment[geAl.size()]);

                if (null != isaSegment && null != ieaSegment) {
                    gsSegment = x12Segments[indexOfFirstGsSegment];

                    if (stSegmentCount > 1) {
                        int gsCount = 0;
                        ArrayList<String> segmentBuffers = new ArrayList<>();
                        X12Document document = new X12Document(docInfo);

                        for (int i = indexOfFirstGsSegment; i <= x12Segments.length - 2; i++) {
                            if (x12Segments[i].getSegmentName().equalsIgnoreCase(EdiConstants.GS_SEGMENT) || i == (x12Segments.length - 1)) {
                                gsCount++;
                                gsSegment = x12Segments[i];

                                if (segmentBuffers.isEmpty()) {
                                    segmentBuffers.add(isaSegment.getParsedSegmentBuffer());
                                    document.addSegment(isaSegment);
                                } else {
                                    addIeaSegmentToCollectionAndSetCollection(document, segmentBuffers, ++numberOfFiles);

                                    segmentBuffers.clear();
                                    segmentBuffers.add(isaSegment.getParsedSegmentBuffer());

                                    document = new X12Document(docInfo);
                                    document.addSegment(isaSegment);
                                }
                            }

                            if (x12Segments[i].getSegmentName().equalsIgnoreCase(EdiConstants.ST_SEGMENT) || (i == x12Segments.length - 2)) {
                                if (segmentBuffers.isEmpty()) {
                                    segmentBuffers.add(isaSegment.getParsedSegmentBuffer());
                                    segmentBuffers.add(gsSegment.getParsedSegmentBuffer());

                                    document.addSegment(isaSegment);
                                    document.addSegment(gsSegment);

                                } else if (segmentBuffers.size() >= 3) {
                                    addGeSegmentToCollection(document, segmentBuffers, gsCount);

                                    addIeaSegmentToCollectionAndSetCollection(document, segmentBuffers, ++numberOfFiles);

                                    segmentBuffers.clear();
                                    segmentBuffers.add(isaSegment.getParsedSegmentBuffer());
                                    segmentBuffers.add(gsSegment.getParsedSegmentBuffer());

                                    document = new X12Document(docInfo);
                                    document.addSegment(isaSegment);
                                    document.addSegment(gsSegment);
                                }
                            }

                            if (x12Segments[i].getSegmentName().equalsIgnoreCase(EdiConstants.GE_SEGMENT)) {
                                addGeSegmentToCollection(document, segmentBuffers, gsCount);
                            } else {
                                segmentBuffers.add(x12Segments[i].getParsedSegmentBuffer());
                                document.addSegment(x12Segments[i]);
                            }
                        }
                    } else {
                        // we have no ST segments - just stick current X12 into a document object
                        X12Document document = new X12Document(docInfo);
                        for (X12Segment segment : x12Segments) {
                            document.addSegment(segment);
                        }
                        document.setDocumentName(this.inboundX12DocumentName);
                        StringBuilder originalBuffer = new StringBuilder(100);
                        for (X12Segment segment : document.getSegments()) {
                            originalBuffer.append(segment.getParsedSegmentBuffer());
                            originalBuffer.append(docInfo.getSegmentTerminator());
                        }
                        document.setParsedDocumentBuffer(originalBuffer.toString());
                        x12Documents.put(this.inboundX12DocumentName, document);
                    }
                } else {
                    if (null == isaSegment) {
                        numberOfFiles = ESeparatorErrorCode.INVALID_ISA_SEGMENT.returnCode;
                    } else {
                        numberOfFiles = ESeparatorErrorCode.MISSING_IEA_SEGMENT.returnCode;
                    }
                }
            }

            return numberOfFiles;
        } else {
            return numberOfFiles;
        }
    }

    private void addGeSegmentToCollection(X12Document x12Document, ArrayList<String> al, int gsCount) {
        ge01Count =  Integer.parseInt(geSegments[(gsCount - 1)].lookupElement(EdiConstants.GE_SEGMENT + "01"));
        String geSegmentNew = geSegments[(gsCount - 1)].getParsedSegmentBuffer().replaceFirst((ge01Count + ""), "1");
        al.add(geSegmentNew);

        X12Segment newGeSegment = new X12Segment(geSegments[(gsCount - 1)]);
        newGeSegment.setElementValue(EdiConstants.GE_SEGMENT + "01", "1");
        x12Document.addSegment(newGeSegment);
    }

    private void addIeaSegmentToCollectionAndSetCollection(X12Document x12Document, ArrayList<String> al, int numberOfFiles) {
        int iea01Element = Integer.parseInt(ieaSegment.lookupElement(EdiConstants.IEA_SEGMENT + "01"));
        String ieaSegmentNew = ieaSegment.getParsedSegmentBuffer().replaceFirst((iea01Element + ""), "1");
        al.add(ieaSegmentNew);

        String document = String.join(x12Document.getSegmentTerminator(),al) + x12Document.getSegmentTerminator();

        X12Segment newIeaSegment = new X12Segment(ieaSegment);
        newIeaSegment.setElementValue(EdiConstants.IEA_SEGMENT + "01", "1");
        x12Document.addSegment(newIeaSegment);

        String key = this.inboundX12DocumentName + "_"+ numberOfFiles;
        this.x12DocumentBuffers.put(key, document);
        x12Document.setDocumentName(key);
        x12Document.setParsedDocumentBuffer(document);
        this.x12Documents.put(key, x12Document);
    }

    private void initializeSegmentCounts(X12Segment[] x12Segments) {
        for (int i = 0; i < x12Segments.length; i++) {
            if (x12Segments[i].getSegmentName() != null) {
                switch (x12Segments[i].getSegmentName()) {
                    case EdiConstants.ISA_SEGMENT:
                        isaSegment = x12Segments[i];
                        break;
                    case EdiConstants.GS_SEGMENT:
                        gsSegment = x12Segments[i];
                        gsSegmentCount++;

                        if (gsSegmentCount == 1) {
                            indexOfFirstGsSegment = i;
                        }
                        break;
                    case EdiConstants.GE_SEGMENT:
                        geSegmentCount++;

                        geAl.add(x12Segments[i]);

                        if (geSegmentCount == 1) {
                            ge01Count = Integer.parseInt(x12Segments[i].lookupElement(EdiConstants.GE_SEGMENT + "01"));
                        }
                        break;
                    case EdiConstants.IEA_SEGMENT:
                        ieaSegment = x12Segments[i];
                        break;
                    case EdiConstants.ST_SEGMENT:
                        stSegmentCount++;

                        if (stSegmentCount == 1) {
                            x12DocumentType = x12Segments[i].lookupElement(EdiConstants.ST_SEGMENT + "01");
                        }
                        break;
                }
            }
        }
    }
}
