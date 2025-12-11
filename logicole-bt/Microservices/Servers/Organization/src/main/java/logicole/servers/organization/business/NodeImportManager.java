package logicole.servers.organization.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.general.tree.Change;
import logicole.common.datamodels.general.tree.TreeChangeRequest;
import logicole.common.datamodels.general.tree.TreeVersion;
import logicole.common.datamodels.organization.NodeImportStatus;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationType;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.organization.dao.OrganizationDao;
import logicole.servers.organization.dao.OrganizationTypeDao;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@ApplicationScoped
public class NodeImportManager extends BaseManager {
    private static final int RECORD_PROGRESS_COUNT = 100;
    private static final String PARENT_NOT_FOUND_MESSAGE_STRUCTURE = "Parent Node %s not found.";
    private static final String ORIGIN_NOT_FOUND_MESSAGE_STRUCTURE = "Origin Node %s not found.";
    private static final String ORIGIN_NODE_IDENTIFIER_DOES_NOT_MATCH_ITEM_FOUND_BY_ID = "Origin Node Identifier %s does not match item found by id %s.";
    private static final String PARENT_NODE_PARENT_NAME_DOES_NOT_MATCH_ITEM_FOUND_BY_ID = "Parent Node Name %s does not match item found by id %s.";

    private static final String STATUS_MOVED_STRUCTURE = "Moving %d Nodes to %s parents";
    private String destinationNodeType = "";

    private final HashMap<String, Organization> parentNodes = new HashMap<>();

    @Inject
    private OrganizationManager organizationManager;
    @Inject
    private OrganizationTypeDao organizationTypeDao;
    @Inject
    private OrganizationDao organizationDao;


    public NodeImportStatus processImportFile(String absolutePath, String purpose, String parentNodeTypeName, Attachment nodeImportRequest) {
        NodeImportStatus nis = new NodeImportStatus();
        nis.importedBy = nodeImportRequest.fileRef.uploadedBy;
        nis.uploadDate = nodeImportRequest.fileRef.uploadDateTime;


        try (FileInputStream inputStream = new FileInputStream(absolutePath)) {
            // This is used to avoid a zip bomb error
            ZipSecureFile.setMinInflateRatio(0);
            Workbook workbook = new XSSFWorkbook(inputStream);
            int numberOfSheets = workbook.getNumberOfSheets();
            for (int i = 0; i < numberOfSheets; i++) {
                switch (purpose) {
                    case "Add Organizations":
                        this.loadNewOrganizations(workbook.getSheetAt(i), purpose, parentNodeTypeName, nis);
                        break;
                    case "Move Organizations":
                        this.moveOrganizations(workbook.getSheetAt(i), purpose, parentNodeTypeName, nis);
                        break;
                    default:
                        throw new ApplicationException("Upload purpose not valid");

                }

            }
        } catch (FileNotFoundException e) {
            String statusMessage = "Node attachment file not found (" + absolutePath + ")" + e.getMessage();
            nis.nodeStatuses.add(statusMessage);
        } catch (IOException e) {
            String statusMessage = "An error occurred while importing Node file '" + absolutePath + "'.";
            nis.nodeStatuses.add(statusMessage);
        }

        return nis;
    }

    private void moveOrganizations(Sheet sheet, String purpose, String parentNodeTypeName, NodeImportStatus nis) {

        String sheetName = sheet.getSheetName();
        OrganizationType parentNodeType = organizationTypeDao.findByName(parentNodeTypeName);
        Organization rootNode = organizationDao.getOrganizationByTypeRefAndOrgName(parentNodeType.getRef(), sheet.getSheetName());

        if (Objects.isNull(rootNode)) {
            nis.nodeStatuses.add("Error - The sheet name is missing or invalid. Ensure the sheet name is set to the value of the starting Node.name for this import.");
            return;
        }

        HashMap<Integer, String> columnNameLookup = buildColumnNameLookup(sheet);

        OrganizationTypeRef newParentTypeRef = organizationTypeDao.findByName(columnNameLookup.get(1)).getRef();
        if (StringUtil.isEmptyOrNull(destinationNodeType)) {
            destinationNodeType = newParentTypeRef.name;
        }
        Organization originNode = null;
        Organization parentNode = null;
        String id = null;
        String parentId = null;

        List<TreeChangeRequest> treeChangeRequests = new ArrayList<>();
        TreeChangeRequest treeChangeRequest;


        Iterator<Row> iterator = sheet.iterator();
        if (iterator.hasNext()) {
            // skip over heading row
            iterator.next();
        }
        int recordCount = 0;
        while (iterator.hasNext()) {
            boolean recordOK = true;
            Row nextRow = iterator.next();
            if (rowContainsData(nextRow)) {
                int progressCount = recordCount % RECORD_PROGRESS_COUNT;

                if ((progressCount == 0) && (recordCount > 0)) {
                    nis.nodeStatuses.add("   Processing sheet '" +
                            sheetName + "' record " + recordCount + ".");
                }

                HashMap<Integer, Object> cellLookup = buildCellLookup(columnNameLookup, nextRow);
                treeChangeRequest = new TreeChangeRequest();
                treeChangeRequest.changeType = Change.EChangeType.Move;

                for (Map.Entry<Integer, Object> keyValuePair : cellLookup.entrySet()) {
                    Object val = keyValuePair.getValue();

                    switch (keyValuePair.getKey()) {
                        case 0:
                            parentId = NodeSheetProcessorUtility.getStringValue(val);
                            if (!StringUtil.isEmptyOrNull(parentId)) {
                                parentNode = getParentOrganization(parentId, newParentTypeRef);
                                if (Objects.isNull(parentNode)) {
                                    nis.nodeStatuses.add(String.format(PARENT_NOT_FOUND_MESSAGE_STRUCTURE, id));
                                    recordOK = false;
                                } else {
                                    treeChangeRequest.newParentId = parentNode.getId();
                                    parentNodes.putIfAbsent(parentId, parentNode);
                                }
                            }
                            break;

                        case 1:
                            if (Objects.nonNull(parentNode)) {
                                String parentName = NodeSheetProcessorUtility.getStringValue(val);
                                if (!StringUtil.isEmptyOrNull(parentName) && !StringUtil.isEmptyOrNull(parentNode.getName())) {
                                    boolean parentNodeMatchesFound = parentNode.getName().equalsIgnoreCase(parentName);
                                    if (!parentNodeMatchesFound) {
                                        nis.nodeStatuses.add(String.format(PARENT_NODE_PARENT_NAME_DOES_NOT_MATCH_ITEM_FOUND_BY_ID, parentName, parentId));
                                        recordOK = false;
                                    }
                                }
                            }
                            break;
                        case 2:
                            id = NodeSheetProcessorUtility.getStringValue(val);
                            if (!StringUtil.isEmptyOrNull(id)) {
                                originNode = organizationDao.findById(id);
                                if (Objects.isNull(originNode)) {
                                    nis.nodeStatuses.add(String.format(ORIGIN_NOT_FOUND_MESSAGE_STRUCTURE, id));
                                    recordOK = false;
                                } else {
                                    treeChangeRequest.orgId = originNode.getId();
                                }
                            }
                            break;
                        case 3:
                            if (Objects.nonNull(originNode)) {
                                String identifier = NodeSheetProcessorUtility.getStringValue(val);
                                if (!StringUtil.isEmptyOrNull(identifier) && !StringUtil.isEmptyOrNull(originNode.nodeIdentifier)) {
                                    boolean matchesFoundOriginNode = originNode.nodeIdentifier.equalsIgnoreCase(identifier);
                                    if (!matchesFoundOriginNode) {
                                        nis.nodeStatuses.add(String.format(ORIGIN_NODE_IDENTIFIER_DOES_NOT_MATCH_ITEM_FOUND_BY_ID, identifier, id));
                                        recordOK = false;
                                    }
                                }
                            }
                            break;
                        case 4:
                            // their name here - change the name?
                            break;
                        default:
                            recordOK = false;
                            nis.nodeStatuses.add("Sheet "
                                    + sheetName
                                    + " contains unknown column: '"
                                    + columnNameLookup.get(keyValuePair.getKey())
                                    + "'");
                            break;

                    }

                }
                if (recordOK) {
                    recordCount++;
                    treeChangeRequests.add(treeChangeRequest);
                }

            }

        }
        if (!treeChangeRequests.isEmpty()) {
            TreeVersion change = organizationManager.updateOrganizationTree(purpose, treeChangeRequests);
            nis.nodeStatuses.add(String.format(STATUS_MOVED_STRUCTURE, change.changes.size(), destinationNodeType));

        }

    }

    private void loadNewOrganizations(Sheet sheet, String purpose, String parentNodeType, NodeImportStatus nis) {

        String sheetName = sheet.getSheetName();
        int count = 0;
        OrganizationType parentType = organizationTypeDao.findByName(parentNodeType);
        Organization parentNode = organizationDao.getOrganizationByTypeRefAndOrgName(parentType.getRef(), sheetName);

        if (Objects.isNull(parentNode)) {
            nis.nodeStatuses.add("Error - The sheet name is missing or invalid. Ensure the sheet name is set to the value of the Node type for this import.");
            return;
        }

        Map<String, Organization> addedOrganizations = new HashMap<>();
        addedOrganizations.put(parentNode.getId(), parentNode);
        OrganizationTypeRef nodeTypeRef = null;
        HashMap<Integer, String> columnNameLookup = buildColumnNameLookup(sheet);

        String parentId = "";
        String nodeId = "";
        String nodeTypeId = "";
        String name = "";
        String nodeIdentifier = "";
        String stationId;


        Iterator<Row> iterator = sheet.iterator();
        if (iterator.hasNext()) {
            // skip over heading row
            iterator.next();
        }
        int recordCount = 0;
        while (iterator.hasNext()) {
            Row nextRow = iterator.next();
            if (rowContainsData(nextRow)) {
                int progressCount = recordCount % RECORD_PROGRESS_COUNT;

                if ((progressCount == 0) && (recordCount > 0)) {
                    nis.nodeStatuses.add("   Processing sheet '" +
                            sheetName + "' record " + recordCount + ".");
                }
                boolean rowInvalid = false;
                HashMap<Integer, Object> cellLookup = buildCellLookup(columnNameLookup, nextRow);
                for (Map.Entry<Integer, Object> keyValuePair : cellLookup.entrySet()) {
                    Object val = keyValuePair.getValue();
                    String cellValue;
                    switch (keyValuePair.getKey()) {
                        case 0:
                            cellValue = NodeSheetProcessorUtility.getStringValue(val);
                            parentId = cellValue.trim();
                            if (!addedOrganizations.containsKey(parentId)) {
                                rowInvalid = true;
                                nis.nodeStatuses.add(String.format("Parent Node not found or out of order %s.", parentId));
                            }
                            break;
                        case 1:
                            cellValue = NodeSheetProcessorUtility.getStringValue(val);
                            nodeId = cellValue.trim();
                            if (addedOrganizations.containsKey(nodeId)) {
                                // already created
                                rowInvalid = true;
                            }
                            break;
                        case 2:
                            cellValue = NodeSheetProcessorUtility.getStringValue(val);
                            nodeTypeId = cellValue.trim();
                            nodeTypeRef = getTypeRef(nodeTypeId);
                            if (Objects.isNull(nodeTypeRef)) {
                                nis.nodeStatuses.add(String.format("Node Type not found %s.", nodeTypeId));
                                rowInvalid = true;
                            }
                            break;
                        case 3:
                            cellValue = NodeSheetProcessorUtility.getStringValue(val);
                            name = cellValue;
                            break;
                        case 4:
                            cellValue = NodeSheetProcessorUtility.getStringValue(val);
                            nodeIdentifier = cellValue.equalsIgnoreCase("undefined") ? "" : cellValue;
                            break;
                        case 5:
                            cellValue = NodeSheetProcessorUtility.getStringValue(val);
                            stationId = cellValue.equalsIgnoreCase("[unknown type]") ? "" : cellValue;
                            if (!rowInvalid) {
                                Organization oldOrg = organizationDao.findById(nodeId);
                                if (Objects.isNull(oldOrg)) {
                                    Organization newOrg = addNewNode(purpose,
                                            nodeIdentifier,
                                            stationId,
                                            name,
                                            parentId,
                                            nodeId,
                                            nodeTypeRef);
                                    addedOrganizations.put(nodeId, newOrg);
                                    count++;
                                    nis.nodeStatuses.add(String.format("%s %s %s- Organization %s created.",
                                            nodeIdentifier, stationId,
                                            newOrg.nodeTypeRef.name,
                                            newOrg.getName()));
                                } else {
                                    String oldOrgId = oldOrg.getId();
                                    nis.nodeStatuses.add(String.format("Organization %s %s already exists.", oldOrgId, oldOrg.getName()));
                                    addedOrganizations.put(oldOrgId, oldOrg);
                                }
                            } else {
                                rowInvalid = false;
                            }
                            break;
                        default:
                            nis.nodeStatuses.add("Sheet "
                                    + sheetName
                                    + " contains unknown column: '"
                                    + columnNameLookup.get(keyValuePair.getKey())
                                    + "'");
                            break;
                    }
                }
                recordCount++;
            }
        }
        nis.nodeStatuses.add("Processed  "
                + recordCount
                + " records. "
                + "Added " + count + " Organizations");

    }

    private OrganizationTypeRef getTypeRef(String typeId) {
        return organizationTypeDao.findById(typeId).getRef();
    }


    public Organization addNewNode(String purpose,
                                   String nodeIdentifier,
                                   String stationId,
                                   String siteName,
                                   String parentNodeId,
                                   String nodeId,
                                   OrganizationTypeRef nodeTypeRef) {
        Organization node = new Organization();
        node._id = new ObjectId(nodeId);

        node.nodeTypeRef = nodeTypeRef;
        node.setName(siteName);

        if (!StringUtil.isEmptyOrNull(nodeIdentifier)) {
            node.nodeIdentifier = nodeIdentifier;
        }

        if (!StringUtil.isEmptyOrNull(stationId)) {
            node.stationIdentifier = stationId;
        }

        return organizationManager.createOrganization(purpose, node, parentNodeId);
    }

    protected HashMap<Integer, String> buildColumnNameLookup(Sheet sheet) {
        HashMap<Integer, String> lookup = new HashMap<>();
        Row row = sheet.getRow(0);
        Iterator<Cell> cellIterator = row.cellIterator();
        while (cellIterator.hasNext()) {
            Cell cell = cellIterator.next();
            if (cell.getCellType() != CellType.BLANK) {
                lookup.put(cell.getColumnIndex(), cell.getStringCellValue());
            }
        }
        return lookup;
    }

    private boolean rowContainsData(Row row) {
        if (row == null) {
            return false;
        }
        if (row.getLastCellNum() <= 0) {
            return false;
        }
        for (int cellNum = row.getFirstCellNum(); cellNum < row.getLastCellNum(); cellNum++) {
            Cell cell = row.getCell(cellNum);
            if (cell != null && cell.getCellType() != CellType.BLANK && !StringUtil.isBlankOrNull(cell.toString())) {
                return true;
            }
        }
        return false;
    }

    protected HashMap<Integer, Object> buildCellLookup(HashMap<Integer, String> columnNameLookup, Row nextRow) {
        Iterator<Cell> cellIterator = nextRow.cellIterator();
        HashMap<Integer, Object> cellLookup = new HashMap<>();
        while (cellIterator.hasNext()) {
            Cell nextCell = cellIterator.next();
            int columnIndex = nextCell.getColumnIndex();
            if (!columnNameLookup.containsKey(columnIndex)) {
                continue;
            }
            Object val = "";
            CellType ct = nextCell.getCellType();
            boolean addValueToLookup = true;
            if (ct == CellType.NUMERIC) {
                if (DateUtil.isCellDateFormatted(nextCell)) {
                    val = nextCell.getDateCellValue();
                } else {
                    val = nextCell.getNumericCellValue();
                }
            } else if (ct == CellType.STRING) {
                val = nextCell.getStringCellValue();
            } else if (ct == CellType.BOOLEAN) {
                val = nextCell.getBooleanCellValue();
            } else {
                addValueToLookup = false;
            }
            if (addValueToLookup) {
                cellLookup.put(columnIndex, val);
            }
        }
        return cellLookup;
    }


    private Organization getParentOrganization(String id, OrganizationTypeRef typeRef) {
        Organization org = parentNodes.getOrDefault(id, null);
        if (Objects.nonNull(org)) {
            return org;
        } else {
            Organization organization = organizationDao.findById(id);
            if (Objects.nonNull(organization) && organization.nodeTypeRef.id.equalsIgnoreCase(typeRef.id)) {
                return organization;
            } else {
                return null;
            }

        }

    }

}
