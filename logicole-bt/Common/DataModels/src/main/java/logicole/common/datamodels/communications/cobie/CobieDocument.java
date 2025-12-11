package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "documentProperties",
        "officeDocumentSettings",
        "excelWorkbook",
        "styles",
        "names",
        "worksheet"
})
@XmlRootElement(name = "Workbook")
public class CobieDocument {

    @XmlElement(name = "DocumentProperties", namespace = "urn:schemas-microsoft-com:office:office")
    public DocumentProperties documentProperties;
    @XmlElement(name = "OfficeDocumentSettings", namespace = "urn:schemas-microsoft-com:office:office")
    public OfficeDocumentSettings officeDocumentSettings;
    @XmlElement(name = "ExcelWorkbook", namespace = "urn:schemas-microsoft-com:office:excel")
    public ExcelWorkbook excelWorkbook;
    @XmlElement(name = "Styles", required = true)
    public CobieDocument.Styles styles;
    @XmlElement(name = "Names")
    public CobieDocument.Names names;
    @XmlElement(name = "Worksheet", required = true)
    public List<WorkSheetContent> worksheet;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "urn:schemas-microsoft-com:office:spreadsheet";
    @XmlAttribute(name = "xmlns:o")
    public String xmlnso = "urn:schemas-microsoft-com:office:office";
    @XmlAttribute(name = "xmlns:x")
    public String xmlnsx = "urn:schemas-microsoft-com:office:excel";
    @XmlAttribute(name = "xmlns:ss")
    public String xmlnsss = "urn:schemas-microsoft-com:office:spreadsheet";
    @XmlAttribute(name = "xmlns:html")
    public String xmlnshtml = "http://www.w3.org/TR/REC-html40";


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "namedRange"
    })
    public static class Names {

        @XmlElement(name = "NamedRange")
        public List<Object> namedRange;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "style"
    })
    public static class Styles {

        @XmlElement(name = "Style", required = true)
        public List<CobieDocument.Styles.Style> style;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "alignment",
                "borders",
                "font",
                "interior",
                "numberFormat",
                "protection"
        })
        public static class Style {

            @XmlElement(name = "Alignment")
            public CobieDocument.Styles.Style.Alignment alignment;
            @XmlElement(name = "Borders")
            public CobieDocument.Styles.Style.Borders borders;
            @XmlElement(name = "Font")
            public CobieDocument.Styles.Style.Font font;
            @XmlElement(name = "Interior")
            public CobieDocument.Styles.Style.Interior interior;
            @XmlElement(name = "NumberFormat")
            public CobieDocument.Styles.Style.NumberFormat numberFormat;
            @XmlElement(name = "Protection")
            public CobieDocument.Styles.Style.Protection protection;
            @XmlAttribute(name = "ID", namespace = "urn:schemas-microsoft-com:office:spreadsheet", required = true)
            public String id;
            @XmlAttribute(name = "Name", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
            public String name;
            @XmlAttribute(name = "Parent", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
            public String parent;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "")
            public static class Alignment {

                @XmlAttribute(name = "Vertical", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String vertical;
                @XmlAttribute(name = "WrapText", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                @XmlSchemaType(name = "unsignedByte")
                public Short wrapText;
                @XmlAttribute(name = "Horizontal", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String horizontal;
                @XmlAttribute(name = "ReadingOrder", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String readingOrder;
                @XmlAttribute(name = "Rotate", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                @XmlSchemaType(name = "unsignedByte")
                public Short rotate;
                @XmlAttribute(name = "ShrinkToFit", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String shrinkToFit;
                @XmlAttribute(name = "Indent", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                @XmlSchemaType(name = "unsignedByte")
                public Short indent;
            }


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "border"
            })
            public static class Borders {

                @XmlElement(name = "Border")
                public List<CobieDocument.Styles.Style.Borders.Border> border;


                @XmlAccessorType(XmlAccessType.FIELD)
                @XmlType(name = "")
                public static class Border {

                    @XmlAttribute(name = "Position", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                    public String position;
                    @XmlAttribute(name = "LineStyle", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                    public String lineStyle;
                    @XmlAttribute(name = "Weight", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                    @XmlSchemaType(name = "unsignedByte")
                    public Short weight;
                    @XmlAttribute(name = "Color", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                    public String color;
                }
            }


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "")
            public static class Font {

                @XmlAttribute(name = "FontName", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String fontName;
                @XmlAttribute(name = "Family", namespace = "urn:schemas-microsoft-com:office:excel", required = true)
                public String family;
                @XmlAttribute(name = "Bold", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                @XmlSchemaType(name = "unsignedByte")
                public Short bold;
                @XmlAttribute(name = "Color", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String color;
                @XmlAttribute(name = "Size", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                @XmlSchemaType(name = "unsignedByte")
                public Short size;
                @XmlAttribute(name = "Underline", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String underline;
            }


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "")
            public static class Interior {

                @XmlAttribute(name = "Color", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String color;
                @XmlAttribute(name = "Pattern", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String pattern;
            }


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "")
            public static class NumberFormat {

                @XmlAttribute(name = "Format", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String format;
            }


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "")
            public static class Protection {

                @XmlAttribute(name = "Protected", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                @XmlSchemaType(name = "unsignedByte")
                public Short protectd;

            }
        }
    }
}
