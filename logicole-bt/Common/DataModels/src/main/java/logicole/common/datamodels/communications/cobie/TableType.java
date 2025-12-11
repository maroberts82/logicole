package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "TableType", propOrder = {
        "column",
        "row"
})
public class TableType {

    @XmlElement(name = "Column")
    public List<ColumnType> column;
    @XmlElement(name = "Row", required = true)
    public List<TableType.Row> row;
    @XmlAttribute(name = "DefaultColumnWidth", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    @XmlSchemaType(name = "unsignedByte")
    public Short defaultColumnWidth;
    @XmlAttribute(name = "ExpandedColumnCount", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    @XmlSchemaType(name = "unsignedByte")
    public Short expandedColumnCount;
    @XmlAttribute(name = "ExpandedRowCount", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    @XmlSchemaType(name = "unsignedShort")
    public Integer expandedRowCount;
    @XmlAttribute(name = "FullColumns", namespace = "urn:schemas-microsoft-com:office:excel")
    @XmlSchemaType(name = "unsignedByte")
    public Short fullColumns;
    @XmlAttribute(name = "FullRows", namespace = "urn:schemas-microsoft-com:office:excel")
    @XmlSchemaType(name = "unsignedByte")
    public Short fullRows;
    @XmlAttribute(name = "DefaultRowHeight", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    public String defaultRowHeight;
    @XmlAttribute(name = "StyleID", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    public String styleID;
    
    
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "cell"
    })
    public static class Row {

        @XmlElement(name = "Cell", required = true)
        public List<TableType.Row.Cell> cell;
        @XmlAttribute(name = "Height", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
        public Float height;
        @XmlAttribute(name = "AutoFitHeight", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
        @XmlSchemaType(name = "unsignedByte")
        public Short autoFitHeight;
        @XmlAttribute(name = "StyleID", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
        public String styleID;
        @XmlAttribute(name = "Index", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
        @XmlSchemaType(name = "unsignedByte")
        public Short index;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "data",
                "namedCell"
        })
        public static class Cell {

            @XmlElement(name = "Data")
            public TableType.Row.Cell.Data data;
            @XmlElement(name = "NamedCell")
            public List<TableType.Row.Cell.NamedCell> namedCell;
            @XmlAttribute(name = "StyleID", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
            public String styleID;
            @XmlAttribute(name = "HRef", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
            public String hRef;
            @XmlAttribute(name = "Index", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
            @XmlSchemaType(name = "unsignedByte")
            public Short index;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "value"
            })
            public static class Data {

                @XmlValue
                public String value;
                @XmlAttribute(name = "Type", namespace = "urn:schemas-microsoft-com:office:spreadsheet", required = true)
                public String type;
                @XmlAttribute(name = "Ticked", namespace = "urn:schemas-microsoft-com:office:excel")
                @XmlSchemaType(name = "unsignedByte")
                public Short ticked;
            }
            
            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "")
            public static class NamedCell {

                @XmlAttribute(name = "Name", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
                public String name;
            }
        }
    }
}