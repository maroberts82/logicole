package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12Parser {
    private static NumberFormat elementFmt = null;
    private int currentBufferIndex = 0;

    static {
        elementFmt = NumberFormat.getIntegerInstance();
        elementFmt.setMinimumIntegerDigits(2);
        elementFmt.setMaximumFractionDigits(2);
    }

    public X12DocumentInfo load(byte[] x12Buffer) {
        X12DocumentInfo docInfo = new X12DocumentInfo();
        boolean success;

        success = loadISAHeader(docInfo, x12Buffer);

        if (success) {
            success = loadRemainder(docInfo, x12Buffer);
        }

        docInfo.setParsedSuccessfully(success);
        return docInfo;
    }

    public X12Document parseX12Document(String buffer) {
        if (!buffer.trim().startsWith(EdiConstants.ISA_SEGMENT)) {
            throw new ApplicationException("Invalid X12 document.");
        }

        X12Document doc = new X12Document();
        doc.setParsedDocumentBuffer(buffer);
        doc.setDataElementSeparator(getSeparator(buffer, EdiConstants.DATA_ELEMENT_SEPARATOR_POSITION));
        doc.setComponentElementSeparator(getSeparator(buffer, EdiConstants.COMPONENT_ELEMENT_SEPARATOR_POSITION));
        doc.setSegmentTerminator(getSeparator(buffer, EdiConstants.SEGMENT_TERMINATOR_POSITION));

        String[] bufferRecords = buffer.split(Pattern.quote(doc.getSegmentTerminator()));
        List<X12Segment> records = doc.getSegments();
        records.clear();
        for (String bufferRecord : bufferRecords) {
            if (!StringUtil.isBlankOrNull(bufferRecord)) {
                X12Segment rec = parseRecord(doc, bufferRecord);
                records.add(rec);
            }
        }

        return doc;
    }

    private X12Segment parseRecord(X12Document parent, String line) {
        X12Segment record = new X12Segment();
        record.setParsedSegmentBuffer(line);
        List<String> fields = new ArrayList<>();



        StringBuilder sb = new StringBuilder(100);
        int idx = 0;
        boolean looping = true;
        while (looping) {
            String s = line.substring(idx, idx + 1);
            idx++;
            if (idx < line.length()) {
                if (s.equals(parent.getDataElementSeparator())) {
                    String field = sb.toString();
                    fields.add(field);
                    sb = new StringBuilder(100);
                } else if(!s.equals("\r") && !s.equals("\n")) {
                    sb.append(s);
                }
            } else {
                sb.append(s);
                String field = sb.toString();
                fields.add(field);
                looping = false;
            }
        }

        String segmentName = fields.get(0);
        record.setSegmentName(segmentName);
        for (int i = 1; i < fields.size(); i++) {
            record.setElementValue(segmentName, i, fields.get(i));
        }

        return record;
    }

    private boolean loadISAHeader(X12DocumentInfo docInfo, byte[] x12Buffer) {
        boolean success = false;
        String segmentID;
        try {
            if (x12Buffer.length >= EdiConstants.SEGMENT_TERMINATOR_POSITION) {
                String x12BufferString = new String(x12Buffer);
                String isaSegment = x12BufferString.substring(0, EdiConstants.SEGMENT_TERMINATOR_POSITION);

                segmentID = isaSegment.substring(0, 3);
                if (segmentID.equals(EdiConstants.ISA_SEGMENT)) {
                    docInfo.setDataElementSeparator(getSeparator(isaSegment,EdiConstants.DATA_ELEMENT_SEPARATOR_POSITION));
                    docInfo.setSegmentTerminator(getSeparator(x12BufferString,EdiConstants.SEGMENT_TERMINATOR_POSITION));
                    docInfo.setComponentElementSeparator(getSeparator(isaSegment,EdiConstants.COMPONENT_ELEMENT_SEPARATOR_POSITION));

                    loadBufferIntoLookupTable(docInfo, isaSegment);
                    success = true;
                    this.currentBufferIndex = EdiConstants.SEGMENT_TERMINATOR_POSITION + 1;
                }
            }
        } catch (IndexOutOfBoundsException e) {
            success = false;
        }

        return success;
    }

    private boolean loadRemainder(X12DocumentInfo docInfo, byte[] x12Buffer) {
        boolean success = false;
        boolean looping = true;
        while (looping) {
            if (currentBufferIndex < x12Buffer.length) {
                String segment = getNextSegment(docInfo, x12Buffer);

                if (segment == null) {
                    looping = false;
                } else {
                    loadBufferIntoLookupTable(docInfo, segment);
                    success = true;
                }
            } else {
                looping = false;
            }
        }

        return success;
    }

    private String getNextSegment(X12DocumentInfo docInfo, byte[] x12Buffer) {
        String segment = null;

        try {
            String buffer = new String(x12Buffer);
            StringBuilder sb = new StringBuilder(100);
            boolean looping = true;

            while (looping) {
                String s;
                s = buffer.substring(this.currentBufferIndex, this.currentBufferIndex + 1);
                this.currentBufferIndex++;
                if (this.currentBufferIndex <= buffer.length()) {
                    if (s.equals(docInfo.getSegmentTerminator())) {
                        segment = sb.toString();
                        looping = false;
                    } else if(!s.equals("\r") && !s.equals("\n")) {
                        sb.append(s);
                    }
                } else {
                    looping = false;
                }
            }
        } catch (IndexOutOfBoundsException e) {
            segment = null;
        }

        return segment;
    }

    private void loadBufferIntoLookupTable(X12DocumentInfo docInfo, String buf) {
        int p = 0;
        int elementIdx = 0;
        boolean looping = true;
        String segmentId = null;
        StringBuilder sb = new StringBuilder();

        X12Segment x12Segment = new X12Segment();
        x12Segment.setParsedSegmentBuffer(buf);
        docInfo.addX12Segment(x12Segment);

        while (looping) {
            String s;
            if (p < buf.length()) {
                s = buf.substring(p, p + 1);
            } else {
                s = buf.substring(p);
            }
            if (p == buf.length() - 1) {
                sb.append(s);
                String key = segmentId + formatInt(elementIdx);
                String val = sb.toString();
                x12Segment.setElementValue(key, val);
                looping = false;
            } else if (s.equals(docInfo.getDataElementSeparator())) {
                if (elementIdx > 0) {
                    String key = segmentId + formatInt(elementIdx);
                    String val = sb.toString();
                    x12Segment.setElementValue(key, val);
                } else {
                    segmentId = sb.toString();
                    x12Segment.setSegmentName(segmentId);
                }
                elementIdx++;
                sb = new StringBuilder();
            } else if (!s.equals("\r") && !s.equals("\n")) {
                sb.append(s);
            }
            p++;
            if (p > buf.length()) {
                looping = false;
            }
        }
    }

    private String getSeparator(String buffer, int bufferPosition) {
        return buffer.substring(bufferPosition, bufferPosition + 1);
    }

    private synchronized String formatInt(int numberToFormat) {
        return elementFmt.format(numberToFormat);
    }
}