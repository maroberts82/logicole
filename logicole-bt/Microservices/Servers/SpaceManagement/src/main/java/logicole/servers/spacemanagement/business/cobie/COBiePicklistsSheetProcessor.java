package logicole.servers.spacemanagement.business.cobie;

import logicole.common.datamodels.asset.businesscontact.EBusinessContactType;
import logicole.common.datamodels.asset.management.ECalendarType;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportNomenclature;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.lookupdata.SpaceCode;
import logicole.servers.spacemanagement.business.COBieExportManager;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import javax.enterprise.context.ApplicationScoped;
import java.util.*;

@ApplicationScoped
public class COBiePicklistsSheetProcessor implements ICOBieSheetProcessor {
    public static final String ORGANIZATION_TYPE_COLUMN = "OrganizationType";
    public static final String ROOM_NAME_LIST_COLUMN = "SpaceNameList";
    public static final String ROOM_NAME_LIST_ALT_COLUMN = "RoomNameList";
    public static final String DEPARTMENT_LIST_COLUMN = "DepartmentList";
    public static final String SERVICE_CUSTOMERS_COLUMN = "ServiceCustomers";
    public static final String ROOM_CODE_LIST_COLUMN = "SpaceCodeList";
    public static final String ROOM_CODE_LIST_ALT_COLUMN = "RoomCodeList";
    public static final String DURATION_UNIT_COLUMN = "DurationUnit";
    public static final String SHEET_TYPE_COLUMN = "SheetType";
    public static final String ATTRIBUTE_TYPE_COLUMN = "AttributeType";
    public static final String RPSS_HIERARCHY_COLUMN = "RPSSHierarchy";
    public static final String RPSS_HIERARCHY_ALT_COLUMN = "DMLSSHierarchy";

    @Override
    public String getSheetName() {
        return "Picklists";
    }

    @Override
    public Integer getSheetIndex() {
        return 18;
    }

    @Override
    public boolean supportsImport() {
        return false;
    }

    @Override
    public boolean supportsExport() {
        return true;
    }

    @Override
    public void processImportRow(String cobieFileImportId, HashMap<String, Object> columns) {
        // import not supported
    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, ORGANIZATION_TYPE_COLUMN, ROOM_NAME_LIST_COLUMN, DEPARTMENT_LIST_COLUMN,
                SERVICE_CUSTOMERS_COLUMN, ROOM_CODE_LIST_COLUMN, DURATION_UNIT_COLUMN, SHEET_TYPE_COLUMN,
                ATTRIBUTE_TYPE_COLUMN, RPSS_HIERARCHY_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        List<String> deptNameList = sortAscending(removeDuplicates(exportData.departmentNameList));
        List<String> serviceNameList = sortAscending(removeDuplicates(exportData.serviceNameList));
        List<String> roomNameList = buildRoomNameList(exportData);
        List<String> roomCodeList = buildRoomCodeList(exportData);
        List<String> orgTypeList = buildOrgTypeList();
        List<String> warrantyDurationList = buildWarrantyUnitList();
        List<String> sheetTypeList = buildSheetTypeList();
        List<String> attributeTypeList = buildAttributeTypeList();
        List<String> hierarchyList = buildHierarchyList(exportData.assetData.nomenclatureList);

        int maxRows = getLargestList(deptNameList, serviceNameList, roomNameList, roomCodeList, hierarchyList,
                orgTypeList, warrantyDurationList, sheetTypeList, attributeTypeList);
        for (int i = 0; i < maxRows; i++) {
            SheetProcessorUtility.createNewRow(sheet);
        }
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Writing organizations column.");
        writeListToColumn(sheet, 0, orgTypeList);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Writing room name column.");
        writeListToColumn(sheet, 1, roomNameList);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Writing department name column.");
        writeListToColumn(sheet, 2, deptNameList);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Writing service name column.");
        writeListToColumn(sheet, 3, serviceNameList);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Writing room code column.");
        writeListToColumn(sheet, 4, roomCodeList);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Writing warranty duration column.");
        writeListToColumn(sheet, 5, warrantyDurationList);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Writing sheet type column.");
        writeListToColumn(sheet, 6, sheetTypeList);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Writing attribute type column.");
        writeListToColumn(sheet, 7, attributeTypeList);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Writing hierarchy column.");
        writeListToColumn(sheet, 8, hierarchyList);
    }

    @Override
    public void applyStyles(String cobieFileExportId, Sheet sheet, COBieCellStyleLookup cellStyleLookup) {
        int numRows = sheet.getLastRowNum();
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 0, 0,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 1, 4,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.DMLSS_DATA));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 5, 7,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 8, 8,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.DMLSS_DATA));

    }

    protected List<String> buildRoomNameList(COBieFileExportData exportData) {
        List<String> roomNameList = new ArrayList<>();
        for (SpaceCode spaceCode : exportData.spaceCodeList) {
            if (!roomNameList.contains(spaceCode.description)) {
                roomNameList.add(spaceCode.description);
            }
        }
        return sortAscending(removeDuplicates(roomNameList));
    }

    protected List<String> buildRoomCodeList(COBieFileExportData exportData) {
        List<String> roomCodeList = new ArrayList<>();
        for (SpaceCode spaceCode : exportData.spaceCodeList) {
            if (!roomCodeList.contains(spaceCode.code)) {
                roomCodeList.add(spaceCode.code);
            }
        }
        return sortAscending(removeDuplicates(roomCodeList));
    }

    protected List<String> buildHierarchyList(List<AssetCOBieExportNomenclature> nomenclatureList) {
        List<String> hierarchyList = new ArrayList<>();
        for (AssetCOBieExportNomenclature nomenclature : nomenclatureList) {
            hierarchyList.add(SheetProcessorUtility.formatHierarchyString(nomenclature));
        }
        return sortAscending(removeDuplicates(hierarchyList));
    }

    protected List<String> buildOrgTypeList() {
        List<String> orgTypeList = new ArrayList<>();
        for (EBusinessContactType type : EBusinessContactType.values()) {
            orgTypeList.add(type.displayText);
        }
        return sortAscending(orgTypeList);
    }

    protected List<String> buildWarrantyUnitList() {
        List<String> warrantyUnitList = new ArrayList<>();
        for (ECalendarType type : ECalendarType.values()) {
            warrantyUnitList.add(type.name());
        }
        return sortAscending(warrantyUnitList);
    }

    protected List<String> buildSheetTypeList() {
        List<String> sheetTypeList = new ArrayList<>();
        sheetTypeList.add("Contact");
        sheetTypeList.add("Facility");
        sheetTypeList.add("Floor");
        sheetTypeList.add("Space");
        sheetTypeList.add("Zone");
        sheetTypeList.add("Type");
        sheetTypeList.add("Component");
        sheetTypeList.add("System");
        sheetTypeList.add("Spare");
        sheetTypeList.add("Resource");
        sheetTypeList.add("Job");
        sheetTypeList.add("Document");
        sheetTypeList.add("Attribute");
        sheetTypeList.add("Coordinate");
        sheetTypeList.add("Connection");
        sheetTypeList.add("Issue");
        return sortAscending(sheetTypeList);
    }

    protected List<String> buildAttributeTypeList() {
        List<String> attributeTypeList = new ArrayList<>();
        attributeTypeList.add("FEATURE");
        attributeTypeList.add("DATA");
        attributeTypeList.add("PHONE");
        attributeTypeList.add("HAZARD");
        attributeTypeList.add("SPEC");
        attributeTypeList.add("CAPACITY");
        attributeTypeList.add("SPACE");
        return sortAscending(attributeTypeList);
    }

    protected int getLargestList(List<String>... args) {
        int maxSize = 0;
        for (List<String> arg : args) {
            if (arg != null) {
                int size = arg.size();
                if (size > maxSize) {
                    maxSize = size;
                }
            }
        }
        return maxSize;
    }

    protected void writeListToColumn(Sheet sheet, int i, List<String> stringList) {
        int rowNum = 1;
        for (String str : stringList) {
            Row row = sheet.getRow(rowNum++);
            SheetProcessorUtility.setRowData(row, i, str);
        }
    }

    protected List<String> sortAscending(List<String> stringList) {
        stringList.sort((a, b) -> {
            if (a != null) {
                return a.compareTo(b);
            } else if (b == null) {
                return 0;
            } else {
                return -1;
            }
        });
        return stringList;
    }

    
    protected List<String> removeDuplicates(List<String> stringList) {
        Set<String> s = new LinkedHashSet<>(stringList);
        ArrayList<String> newList = new ArrayList<>();
        newList.addAll(s);
        return newList;
    }
}
