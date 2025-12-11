package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.string.StringUtil;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;
import java.util.TreeSet;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12Segment {
    private static NumberFormat elementFmt = null;


    private String parsedSegmentBuffer = null;
    private String segmentName = null;
    private TreeMap<String, String> elementLookup = new TreeMap<>();

    public X12Segment() {
    }

    public X12Segment(X12Segment x12Segment) {
        Objects.requireNonNull(x12Segment, "The X12 segment supplied was null");
        this.parsedSegmentBuffer = x12Segment.parsedSegmentBuffer;
        this.segmentName = x12Segment.segmentName;
        this.elementLookup.putAll(x12Segment.elementLookup);
    }

    static {
        elementFmt = NumberFormat.getIntegerInstance();
        elementFmt.setMinimumIntegerDigits(2);
        elementFmt.setMaximumFractionDigits(2);
    }

    public String lookupElement(String segmentId) {
        String element = null;
        if (elementLookup != null) {
            element = elementLookup.get(segmentId);
        }

        return element;
    }

    public String lookupElement(String segmentName, int fieldIndex) {
        String key = segmentName + formatInt(fieldIndex);
        return lookupElement(key);
    }

    public List<String> getElements() {
        List<String> elements = new ArrayList<>();
        for (String key: new TreeSet<String>(elementLookup.keySet())) {
            elements.add(elementLookup.get(key));
        }
        return elements;
    }

    public int getElementCount() {
        List<String> elements = getElements();
        return elements.size();
    }

    public void setElementValue(String segmentId, String segmentValue) {
        if (null != elementLookup) {
            this.elementLookup.put(segmentId, segmentValue);
        }
    }

    public void setElementValue(String segmentName, int fieldIndex, String segmentValue) {
        String key = segmentName + formatInt(fieldIndex);
        setElementValue(key, segmentValue);
    }

    public void setElementValue(int fieldIndex, String segmentValue) {
        String key = this.segmentName + formatInt(fieldIndex);
        setElementValue(key, segmentValue);
    }

    public String getSegmentName() {
        return segmentName;
    }

    public void setSegmentName(String segmentName) { this.segmentName = segmentName; }

    public String getParsedSegmentBuffer() {
        return parsedSegmentBuffer;
    }

    public void setParsedSegmentBuffer(String parsedSegmentBuffer) {
        this.parsedSegmentBuffer = parsedSegmentBuffer;
    }

    public String getCurrentSegmentBuffer(String dataElementSeparator, String componentElementSeparator) {
        String currentBuffer = this.segmentName + dataElementSeparator +
                               String.join(dataElementSeparator, getElements());

        if (this.segmentName.equalsIgnoreCase(EdiConstants.ISA_SEGMENT) &&
            (!currentBuffer.endsWith(dataElementSeparator + componentElementSeparator))) {
            if (currentBuffer.endsWith(dataElementSeparator)) {
                currentBuffer = currentBuffer + componentElementSeparator;
            } else {
                currentBuffer = currentBuffer + dataElementSeparator + componentElementSeparator;
            }
        }

    	return currentBuffer;
	}

	public String constructElementAsComponent(String firstPart, String componentSeparator, String secondPart) {
        String returnComponent = "";
        if (!StringUtil.isEmptyOrNull(firstPart)) {
            if (StringUtil.isEmptyOrNull(secondPart)) {
                returnComponent = firstPart;
            } else {
                returnComponent = String.format("%s%s%s", firstPart, componentSeparator, secondPart);
            }
        }

        return returnComponent;
    }

    public void removeTrailingEmptyDataElements() {
        String lastKey;

        while (!elementLookup.isEmpty()) {
            lastKey = elementLookup.lastKey();
            String value = elementLookup.get(lastKey);
            if (StringUtil.isEmptyOrNull(value)) {
                elementLookup.remove(lastKey);
            } else {
                break;
            }
        }
    }

    private synchronized String formatInt(int numberToFormat) {
        return elementFmt.format(numberToFormat);
    }
}