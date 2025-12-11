package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class CobieDocumentFactory {
    public CobieDocument createWorkbook() {
        return new CobieDocument();
    }

    public TableType createTableType() {
        return new TableType();
    }

    public TableType.Row createTableTypeRow() {
        return new TableType.Row();
    }

    public TableType.Row.Cell createTableTypeRowCell() {
        return new TableType.Row.Cell();
    }

    public CobieDocument.Styles createWorkbookStyles() {
        return new CobieDocument.Styles();
    }

    public CobieDocument.Styles.Style createWorkbookStylesStyle() {
        return new CobieDocument.Styles.Style();
    }

    public CobieDocument.Styles.Style.Borders createWorkbookStylesStyleBorders() {
        return new CobieDocument.Styles.Style.Borders();
    }

    public CobieDocument.Names createWorkbookNames() {
        return new CobieDocument.Names();
    }

    public WorkSheetContent createWorkSheetContent() {
        return new WorkSheetContent();
    }

    public NamedRangeType createNamedRangeType() {
        return new NamedRangeType();
    }

    public ColumnType createColumnType() {
        return new ColumnType();
    }

    public NamesType createNamesType() {
        return new NamesType();
    }

    public TableType.Row.Cell.Data createTableTypeRowCellData() {
        return new TableType.Row.Cell.Data();
    }

    public TableType.Row.Cell.NamedCell createTableTypeRowCellNamedCell() {
        return new TableType.Row.Cell.NamedCell();
    }

    public CobieDocument.Styles.Style.Alignment createWorkbookStylesStyleAlignment() {
        return new CobieDocument.Styles.Style.Alignment();
    }

    public CobieDocument.Styles.Style.Font createWorkbookStylesStyleFont() {
        return new CobieDocument.Styles.Style.Font();
    }

    public CobieDocument.Styles.Style.Interior createWorkbookStylesStyleInterior() {
        return new CobieDocument.Styles.Style.Interior();
    }

    public CobieDocument.Styles.Style.NumberFormat createWorkbookStylesStyleNumberFormat() {
        return new CobieDocument.Styles.Style.NumberFormat();
    }

    public CobieDocument.Styles.Style.Protection createWorkbookStylesStyleProtection() {
        return new CobieDocument.Styles.Style.Protection();
    }

    public CobieDocument.Styles.Style.Borders.Border createWorkbookStylesStyleBordersBorder() {
        return new CobieDocument.Styles.Style.Borders.Border();
    }

    public DocumentProperties createDocumentProperties() {
        return new DocumentProperties();
    }

    public OfficeDocumentSettings createOfficeDocumentSettings() {
        return new OfficeDocumentSettings();
    }

    public WorksheetOptions createWorksheetOptions() {
        return new WorksheetOptions();
    }

    public WorksheetOptions.Panes createWorksheetOptionsPanes() {
        return new WorksheetOptions.Panes();
    }

    public WorksheetOptions.PageSetup createWorksheetOptionsPageSetup() {
        return new WorksheetOptions.PageSetup();
    }

    public ExcelWorkbook createExcelWorkbook() {
        return new ExcelWorkbook();
    }

    public AutoFilter createAutoFilter() {
        return new AutoFilter();
    }

    public WorksheetOptions.Print createWorksheetOptionsPrint() {
        return new WorksheetOptions.Print();
    }

    public DataValidation createDataValidation() {
        return new DataValidation();
    }

    public Sorting createSorting() {
        return new Sorting();
    }

    public WorksheetOptions.Panes.Pane createWorksheetOptionsPanesPane() {
        return new WorksheetOptions.Panes.Pane();
    }

    public WorksheetOptions.PageSetup.PageMargins createWorksheetOptionsPageSetupPageMargins() {
        return new WorksheetOptions.PageSetup.PageMargins();
    }

    public WorksheetOptions.PageSetup.Header createWorksheetOptionsPageSetupHeader() {
        return new WorksheetOptions.PageSetup.Header();
    }

    public WorksheetOptions.PageSetup.Footer createWorksheetOptionsPageSetupFooter() {
        return new WorksheetOptions.PageSetup.Footer();
    }
}
