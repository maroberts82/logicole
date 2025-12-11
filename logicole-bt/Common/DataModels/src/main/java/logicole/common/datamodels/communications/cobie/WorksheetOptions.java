package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {

})
@XmlRootElement(name = "WorksheetOptions")
public class WorksheetOptions {

    @XmlElement(name = "Selected")
    public Object selected;
    @XmlElement(name = "Unsynced")
    public Object unsynced;
    @XmlElement(name = "FitToPage")
    public Object fitToPage;
    @XmlElement(name = "PageBreakZoom")
    public Object pageBreakZoom;
    @XmlElement(name = "PageSetup")
    public WorksheetOptions.PageSetup pageSetup;
    @XmlElement(name = "TabColorIndex")
    @XmlSchemaType(name = "unsignedByte")
    public Short tabColorIndex;
    @XmlElement(name = "Print")
    public WorksheetOptions.Print print;
    @XmlElement(name = "LeftColumnVisible")
    @XmlSchemaType(name = "unsignedByte")
    public Short leftColumnVisible;
    @XmlElement(name = "Zoom")
    public Object zoom;
    @XmlElement(name = "FreezePanes")
    public Object freezePanes;
    @XmlElement(name = "FrozenNoSplit")
    public Object frozenNoSplit;
    @XmlElement(name = "SplitHorizontal")
    @XmlSchemaType(name = "unsignedByte")
    public Short splitHorizontal;
    @XmlElement(name = "SplitVertical")
    @XmlSchemaType(name = "unsignedByte")
    public Short splitVertical;
    @XmlElement(name = "TopRowBottomPane")
    @XmlSchemaType(name = "unsignedShort")
    public Integer topRowBottomPane;
    @XmlElement(name = "LeftColumnRightPane")
    @XmlSchemaType(name = "unsignedByte")
    public Short leftColumnRightPane;
    @XmlElement(name = "ActivePane")
    @XmlSchemaType(name = "unsignedByte")
    public Short activePane;
    @XmlElement(name = "Panes")
    public WorksheetOptions.Panes panes;
    @XmlElement(name = "ProtectObjects")
    public String protectObjects;
    @XmlElement(name = "ProtectScenarios")
    public String protectScenarios;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "urn:schemas-microsoft-com:office:excel";

    
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "header",
            "footer",
            "pageMargins"
    })
    public static class PageSetup {

        @XmlElement(name = "PageMargins")
        public WorksheetOptions.PageSetup.PageMargins pageMargins;
        @XmlElement(name = "Header")
        public WorksheetOptions.PageSetup.Header header;
        @XmlElement(name = "Footer")
        public WorksheetOptions.PageSetup.Footer footer;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "")
        public static class Footer {

            @XmlAttribute(name = "Margin", namespace = "urn:schemas-microsoft-com:office:excel")
            public Float margin;
            @XmlAttribute(name = "Data", namespace = "urn:schemas-microsoft-com:office:excel")
            public String data;
        }


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "")
        public static class Header {

            @XmlAttribute(name = "Margin", namespace = "urn:schemas-microsoft-com:office:excel")
            public Float margin;
        }


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "")
        public static class PageMargins {

            @XmlAttribute(name = "Bottom", namespace = "urn:schemas-microsoft-com:office:excel", required = true)
            public Float bottom;
            @XmlAttribute(name = "Left", namespace = "urn:schemas-microsoft-com:office:excel", required = true)
            public Float left;
            @XmlAttribute(name = "Right", namespace = "urn:schemas-microsoft-com:office:excel", required = true)
            public Float right;
            @XmlAttribute(name = "Top", namespace = "urn:schemas-microsoft-com:office:excel", required = true)
            public Float top;
        }
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "pane"
    })
    public static class Panes {

        @XmlElement(name = "Pane", required = true)
        public List<WorksheetOptions.Panes.Pane> pane;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {

        })
        public static class Pane {

            @XmlElement(name = "Number")
            @XmlSchemaType(name = "unsignedByte")
            public short number;
            @XmlElement(name = "RangeSelection")
            public String rangeSelection;
            @XmlElement(name = "ActiveRow")
            @XmlSchemaType(name = "unsignedShort")
            public Integer activeRow;
            @XmlElement(name = "ActiveCol")
            @XmlSchemaType(name = "unsignedByte")
            public Short activeCol;
        }
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "fitHeight",
            "validPrinterInfo",
            "scale",
            "horizontalResolution",
            "verticalResolution"
    })
    public static class Print {

        @XmlElement(name = "FitHeight")
        public Object fitHeight;
        @XmlElement(name = "ValidPrinterInfo", required = true)
        public Object validPrinterInfo;
        @XmlElement(name = "Scale")
        public Object scale;
        @XmlElement(name = "HorizontalResolution")
        @XmlSchemaType(name = "unsignedShort")
        public int horizontalResolution;
        @XmlElement(name = "VerticalResolution")
        @XmlSchemaType(name = "unsignedShort")
        public int verticalResolution;
    }
}
