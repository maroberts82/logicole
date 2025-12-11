package logicole.servers.spacemanagement.business.cobie;

import org.apache.poi.ss.usermodel.Workbook;

import logicole.common.general.constants.DateAndTime;

import java.util.Hashtable;

public class COBieCellStyleLookup {
    private Hashtable<ECOBieCellStyleType, COBieCellStyle> cellStyleLookup = new Hashtable<>();

    private COBieCellStyleLookup() {

    }

    public COBieCellStyleLookup(Workbook workbook) {
        cellStyleLookup.put(ECOBieCellStyleType.HEADER, SheetProcessorUtility.createHeaderCellStyle(workbook));
        cellStyleLookup.put(ECOBieCellStyleType.FOREIGN_KEY,
                SheetProcessorUtility.createFillColorStyle(workbook, SheetProcessorUtility.FOREIGN_KEY_COLOR));
        cellStyleLookup.put(ECOBieCellStyleType.EXTERNAL_REFERENCE,
                SheetProcessorUtility.createFillColorStyle(workbook, SheetProcessorUtility.EXTERNAL_REFERENCE_COLOR));
        cellStyleLookup.put(ECOBieCellStyleType.LOCAL_IMPLEMENTERS_AGREEMENT, SheetProcessorUtility
                .createFillColorStyle(workbook, SheetProcessorUtility.LOCAL_IMPLEMENTERS_AGREEMENTS_COLOR));
        cellStyleLookup.put(ECOBieCellStyleType.NOT_USED,
                SheetProcessorUtility.createFillColorStyle(workbook, SheetProcessorUtility.NOT_USED_COLOR));
        cellStyleLookup.put(ECOBieCellStyleType.REQUIRED,
                SheetProcessorUtility.createFillColorStyle(workbook, SheetProcessorUtility.REQUIRED_COLOR));
        cellStyleLookup.put(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED, SheetProcessorUtility
                .createFillColorStyle(workbook, SheetProcessorUtility.SPECIFIED_AS_REQUIRED_COLOR));
        cellStyleLookup.put(ECOBieCellStyleType.DMLSS_DATA,
                SheetProcessorUtility.createFillColorStyle(workbook, SheetProcessorUtility.DMLSS_DATA_COLOR));

        COBieCellStyle requiredDateStyle = SheetProcessorUtility.createFillColorStyle(workbook,
                SheetProcessorUtility.REQUIRED_COLOR);
        requiredDateStyle.cellStyle
                .setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat(DateAndTime.DATE_PATTERN_MDY));
        cellStyleLookup.put(ECOBieCellStyleType.REQUIRED_DATE, requiredDateStyle);

        COBieCellStyle specAsReqdDateStyle = SheetProcessorUtility.createFillColorStyle(workbook, 
                SheetProcessorUtility.SPECIFIED_AS_REQUIRED_COLOR);
        specAsReqdDateStyle.cellStyle
                .setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat(DateAndTime.DATE_PATTERN_MDY));
        cellStyleLookup.put(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED_DATE, specAsReqdDateStyle);
    }

    public COBieCellStyle getCellStyle(ECOBieCellStyleType styleType) {
        return cellStyleLookup.get(styleType);
    }
}
