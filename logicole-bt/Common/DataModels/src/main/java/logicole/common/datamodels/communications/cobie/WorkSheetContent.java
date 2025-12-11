package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "WorkSheetContent", propOrder = {
        "names",
        "table",
        "worksheetOptions",
        "autoFilter",
        "dataValidation",
        "sorting"
})
public class WorkSheetContent {
    @XmlElement(name = "Names")
    public NamesType names;
    @XmlElement(name = "Table")
    public TableType table;
    @XmlElement(name = "WorksheetOptions", namespace = "urn:schemas-microsoft-com:office:excel")
    public WorksheetOptions worksheetOptions;
    @XmlElement(name = "AutoFilter", namespace = "urn:schemas-microsoft-com:office:excel")
    public AutoFilter autoFilter;
    @XmlElement(name = "DataValidation", namespace = "urn:schemas-microsoft-com:office:excel")
    public DataValidation dataValidation;
    @XmlElement(name = "Sorting", namespace = "urn:schemas-microsoft-com:office:excel")
    public Sorting sorting;
    @XmlAttribute(name = "Bottom", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    public Float bottom;
    @XmlAttribute(name = "Left", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    public Float left;
    @XmlAttribute(name = "Right", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    public Float right;
    @XmlAttribute(name = "Top", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    public Float top;
    @XmlAttribute(name = "Name", namespace = "urn:schemas-microsoft-com:office:spreadsheet", required = true)
    public SheetTabs name;
}