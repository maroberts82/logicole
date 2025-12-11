package logicole.servers.communications.utils;

import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.xml.datatype.XMLGregorianCalendar;

@ApplicationScoped
public class XmlDocumentUtil {
    private static final String XML_VERSION_PATTERN_SHORT = "<\\?xml version=\"1\\.0\"\\?>";
    private static final String XML_VERSION_PATTERN_SHORT_WITH_ENCODING = "<\\?xml version=\"1\\.0\" encoding=\"UTF-8\"\\?>";
    private static final String XML_VERSION_PATTERN_LONG = "<\\?xml version=\"1\\.0\" encoding=\"UTF-8\" standalone=\"no\"\\?>";
    private static final String XML_VERSION_LONG = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>";
    private static final String XML_VERSION_SHORT = "<?xml version=\"1.0\"?>";
    private static final String XML_VERSION_SHORT_WITH_ENCODING = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";
    private static final String EXCEL_PROGRAM_ID = "<?mso-application progid=\"Excel.Sheet\"?>";

    public static String cleanXml(String inXml) {
        if (!StringUtil.isBlankOrNull(inXml)) {
            inXml = inXml.replaceAll("\\s*<\\w+\\s*/>", "");
            inXml = inXml.replaceAll("\\s*<\\w+\\s*></\\w+\\s*>", "");
            inXml = inXml.replaceAll("\\s*<\\w+:\\w+\\s*/>", "");
            inXml = inXml.replaceAll("\\s*<\\w+:\\w+\\s+xmlns:\\w+=.+/>", "");
            inXml = inXml.replaceAll("\\s*<\\w+:\\w+\\s+xmlns:\\w+=\"urn:schemas-microsoft-com:office:\\w+\"\\s*/>", "");
            inXml = inXml.replaceAll("\\s*<\\w+\\s+xmlns:\\w+=\"urn:schemas-microsoft-com:office:\\w+\"\\s*/>", "");
        }

        return inXml;
    }

    public static String cleanXml(String inXml, boolean removeLineSeparators) {
        inXml = cleanXml(inXml);

        if (removeLineSeparators) {
            inXml = removeLineSeparators(inXml);
        }

        return inXml;
    }

    public static String removeLineSeparators(String inXml) {
        return inXml.replaceAll(System.lineSeparator(), "");
    }

    public static String addXmlVersionAndExcelProgramType(String inXml, boolean addLineSeperator, EXmlVersionType type) {
        return addXmlVersion(addExcelProgramType(inXml, addLineSeperator), addLineSeperator, type);
    }

    public static String addXmlVersion(String inXml, boolean addLineSeperator, EXmlVersionType type) {

        if (type == EXmlVersionType.L) {
            inXml = inXml.replaceAll(XML_VERSION_PATTERN_LONG, "");
        } else if (type == EXmlVersionType.E) {
            inXml = inXml.replaceAll(XML_VERSION_PATTERN_SHORT_WITH_ENCODING, "");
        } else {
            inXml = inXml.replaceAll(XML_VERSION_PATTERN_SHORT, "");
        }

        return addLineSeperator ? getXmlVersion(type) + System.lineSeparator() + inXml : getXmlVersion(type) + inXml;
    }

    public static String getXmlVersion(EXmlVersionType type) {
        String returnVersion;

        if (type == EXmlVersionType.L) {
            returnVersion = XML_VERSION_LONG;
        } else if (type == EXmlVersionType.E) {
            returnVersion = XML_VERSION_SHORT_WITH_ENCODING;
        } else {
            returnVersion = XML_VERSION_SHORT;
        }

        return returnVersion;
    }

    public static String addExcelProgramType(String inXml, boolean addLineSeperator) {
        return addLineSeperator ? EXCEL_PROGRAM_ID + System.lineSeparator() + inXml : EXCEL_PROGRAM_ID + inXml;
    }

    public static String getXmlDateTime(XMLGregorianCalendar xgc) {
        String dateTime = "";

        if (xgc != null) {
            dateTime = xgc.toXMLFormat();
            if (dateTime.length() > 19) {
                dateTime = dateTime.substring(0, 19);
            }
        }

        return dateTime;
    }

    public static String getXmlDate(XMLGregorianCalendar xgc) {
        String date = "";

        if (xgc != null) {
            date = xgc.toXMLFormat();
            if (date.length() > 10) {
                date = date.substring(0, 10);
            }
        }

        return date;
    }

    public static String fixCobieWorkbookNamespaces(String inXml) {
        inXml = inXml.replaceAll("<Workbook", "<ss:Workbook");
        inXml = inXml.replaceAll("</Workbook", "</ss:Workbook");

        inXml = inXml.replaceAll("\\w+:DocumentProperties", "DocumentProperties");
        inXml = inXml.replaceAll("\\s*xmlns:[A-Za-z_][A-Za-z][A-Za-z]+[0-9]+=\"urn:schemas-microsoft-com:office:office\"", "");

        inXml = inXml.replaceAll("\\w+:OfficeDocumentSettings", "OfficeDocumentSettings");
        inXml = inXml.replaceAll("\\s*xmlns:[A-Za-z_][A-Za-z][A-Za-z]+[0-9]+=\"urn:schemas-microsoft-com:office:office\"", "");

        inXml = inXml.replaceAll("\\w+:ExcelWorkbook", "ExcelWorkbook");
        inXml = inXml.replaceAll("\\s*xmlns:[A-Za-z_][A-Za-z][A-Za-z]+[0-9]+=\"urn:schemas-microsoft-com:office:excel\"", "");

        inXml = inXml.replaceAll("<Style", "<ss:Style");
        inXml = inXml.replaceAll("</Style", "</ss:Style");
        inXml = inXml.replaceAll("\\s*xmlns:[A-Za-z_][A-Za-z][A-Za-z]+[0-9]+=\"urn:schemas-microsoft-com:office:spreadsheet\"", "");
        inXml = fixCobieAttribute(inXml, "ID", "ss");
        inXml = fixCobieAttribute(inXml, "Name", "ss");
        inXml = fixCobieAttribute(inXml, "Parent", "ss");
        inXml = inXml.replaceAll("<Alignment", "<ss:Alignment");
        inXml = inXml.replaceAll("</Alignment", "</ss:Alignment");
        inXml = fixCobieAttribute(inXml, "Vertical", "ss");
        inXml = fixCobieAttribute(inXml, "WrapText", "ss");
        inXml = fixCobieAttribute(inXml, "Horizontal", "ss");
        inXml = fixCobieAttribute(inXml, "ReadingOrder", "ss");
        inXml = fixCobieAttribute(inXml, "Rotate", "ss");
        inXml = fixCobieAttribute(inXml, "ShrinkToFit", "ss");
        inXml = fixCobieAttribute(inXml, "Indent", "ss");
        inXml = inXml.replaceAll("<Border", "<ss:Border");
        inXml = inXml.replaceAll("</Border", "</ss:Border");
        inXml = fixCobieAttribute(inXml, "Position", "ss");
        inXml = fixCobieAttribute(inXml, "LineStyle", "ss");
        inXml = fixCobieAttribute(inXml, "Weight", "ss");
        inXml = fixCobieAttribute(inXml, "Color", "ss");
        inXml = inXml.replaceAll("<Font", "<ss:Font");
        inXml = inXml.replaceAll("</Font", "</ss:Font");
        inXml = fixCobieAttribute(inXml, "FontName", "ss");
        inXml = fixCobieAttribute(inXml, "Family", "ss");
        inXml = fixCobieAttribute(inXml, "Bold", "ss");
        inXml = fixCobieAttribute(inXml, "Color", "ss");
        inXml = fixCobieAttribute(inXml, "Size", "ss");
        inXml = fixCobieAttribute(inXml, "Underline", "ss");
        inXml = inXml.replaceAll("<Interior", "<ss:Interior");
        inXml = inXml.replaceAll("</Interior", "</ss:Interior");
        inXml = fixCobieAttribute(inXml, "Color", "ss");
        inXml = fixCobieAttribute(inXml, "Pattern", "ss");
        inXml = inXml.replaceAll("</NumberFormat", "</ss:Interior");
        inXml = fixCobieAttribute(inXml, "Format", "ss");
        inXml = inXml.replaceAll("</Protection", "</ss:Interior");
        inXml = fixCobieAttribute(inXml, "Protected", "ss");

        inXml = inXml.replaceAll("<Worksheet ", "<ss:Worksheet ");
        inXml = inXml.replaceAll("</Worksheet>", "</ss:Worksheet>");
        inXml = fixCobieAttribute(inXml, "Name", "ss");

        inXml = inXml.replaceAll("<Names ", "<ss:Names ");
        inXml = inXml.replaceAll("</Names>", "</ss:Names>");
        inXml = inXml.replaceAll("<NamedRange", "<ss:NamedRange");
        inXml = inXml.replaceAll("</NamedRange", "</ss:NamedRange");
        inXml = fixCobieAttribute(inXml, "Name", "ss");
        inXml = fixCobieAttribute(inXml, "RefersTo", "ss");
        inXml = fixCobieAttribute(inXml, "Hidden", "ss");

        inXml = inXml.replaceAll("<Table", "<ss:Table");
        inXml = inXml.replaceAll("</Table>", "</ss:Table>");
        inXml = fixCobieAttribute(inXml, "DefaultColumnWidth", "ss");
        inXml = fixCobieAttribute(inXml, "ExpandedColumnCount", "ss");
        inXml = fixCobieAttribute(inXml, "ExpandedRowCount", "ss");
        inXml = fixCobieAttribute(inXml, "FullColumns", "ss");
        inXml = fixCobieAttribute(inXml, "FullRows", "ss");
        inXml = fixCobieAttribute(inXml, "DefaultRowHeight", "ss");
        inXml = fixCobieAttribute(inXml, "StyleID", "ss");

        inXml = inXml.replaceAll("<Column", "<ss:Column");
        inXml = inXml.replaceAll("</Column>", "</ss:Column>");
        inXml = fixCobieAttribute(inXml, "Width", "ss");
        inXml = fixCobieAttribute(inXml, "Span", "ss");
        inXml = fixCobieAttribute(inXml, "Index", "ss");
        inXml = fixCobieAttribute(inXml, "AutoFitWidth", "ss");
        inXml = fixCobieAttribute(inXml, "StyleID", "ss");

        inXml = inXml.replaceAll("<Row", "<ss:Row");
        inXml = inXml.replaceAll("</Row>", "</ss:Row>");
        inXml = fixCobieAttribute(inXml, "Height", "ss");
        inXml = fixCobieAttribute(inXml, "AutoFitHeight", "ss");
        inXml = fixCobieAttribute(inXml, "StyleID", "ss");
        inXml = fixCobieAttribute(inXml, "Index", "ss");

        inXml = inXml.replaceAll("<Cell", "<ss:Cell");
        inXml = inXml.replaceAll("</Cell>", "</ss:Cell>");
        inXml = fixCobieAttribute(inXml, "StyleID", "ss");
        inXml = fixCobieAttribute(inXml, "HRef", "ss");
        inXml = fixCobieAttribute(inXml, "Index", "ss");

        inXml = inXml.replaceAll("<Data", "<ss:Data");
        inXml = inXml.replaceAll("</Data>", "</ss:Data>");
        inXml = fixCobieAttribute(inXml, "Type", "ss");
        inXml = fixCobieAttribute(inXml, "Ticked", "x");

        inXml = inXml.replaceAll("<NamedCell", "<ss:NamedCell");
        inXml = inXml.replaceAll("</NamedCell>", "</ss:NamedCell>");
        inXml = fixCobieAttribute(inXml, "Name", "ss");

        inXml = inXml.replaceAll("\\w+:WorksheetOptions", "WorksheetOptions");
        inXml = inXml.replaceAll("\\s*xmlns:[A-Za-z_][A-Za-z][A-Za-z]+[0-9]+=\"urn:schemas-microsoft-com:office:excel\"", "");
        inXml = fixCobieAttribute(inXml, "Bottom", "x");
        inXml = fixCobieAttribute(inXml, "Left", "x");
        inXml = fixCobieAttribute(inXml, "Right", "x");
        inXml = fixCobieAttribute(inXml, "Top", "x");
        inXml = fixCobieAttribute(inXml, "Margin", "x");
        inXml = fixCobieAttribute(inXml, "Data", "x");

        inXml = inXml.replaceAll("\\w+:AutoFilter", "AutoFilter");
        inXml = fixCobieAttribute(inXml, "Range", "x");

        return inXml;
    }

    public static String fixCobieAttribute(String inXml, String attribute, String namespaceReplacement) {
        return inXml.replaceAll("\\w+:" + attribute + "=", namespaceReplacement + ":" + attribute + "=");
    }

    public enum EXmlVersionType {
        L, //Long
        S, //Short
        E; //Short with Encoding
    }
}
