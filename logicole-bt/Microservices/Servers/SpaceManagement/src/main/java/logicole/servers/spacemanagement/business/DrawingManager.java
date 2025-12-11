package logicole.servers.spacemanagement.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.space.DrawingDashboardInfo;
import logicole.common.datamodels.space.ERoomDiscrepancyType;
import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.FloorPlanDiscrepancy;
import logicole.common.datamodels.space.RoomDiscrepancy;
import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.staging.StagingFloorPlan;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.business.conversion.FloorPlanSvgUtility;
import logicole.servers.spacemanagement.business.conversion.models.DxfToSvgConversionConfiguration;
import logicole.servers.spacemanagement.dao.ConfigurationDao;
import logicole.servers.spacemanagement.dao.FloorDao;
import logicole.servers.spacemanagement.dao.FloorPlanDiscrepancyDao;
import logicole.servers.spacemanagement.dao.RoomDao;
import logicole.servers.spacemanagement.dao.StagingFloorPlanDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@ApplicationScoped
public class DrawingManager extends BaseManager {

    @Inject
    private FloorDao floorDao;
    @Inject
    private StagingFloorPlanDao stagingFloorPlanDao;
    @Inject
    private FloorPlanDiscrepancyDao floorPlanDiscrepancyDao;
    @Inject
    private RoomDao roomDao;
    @Inject
    private ConfigurationDao configurationDao;
    @Inject
    private FloorPlanSvgUtility floorPlanSvgUtility;
    @Inject
    private ConversionConfigurationManager conversionConfigurationManager;

    public String getUserName() {
        return getCurrentUser().fullName;
    }

    public Floor updateDrawingActive(String floorId, Boolean isActive) {
        Floor floor = floorDao.findById(floorId);
        if (!floor.isDrawingActive.equals(isActive)) {
            floor.isDrawingActive = isActive;
            floor = floorDao.update(floor);
        }
        return floor;
    }

    public Floor addDrawing(String floorId, Attachment drawingRecord) {
        Floor floor = floorDao.findById(floorId);
        floor.drawing = drawingRecord;
        floor.isDrawingActive = true;
        floor.drawingName = drawingRecord.fileRef.uploadedFileName;
        floor.conversionNotes.clear();
        Note conversionNote = createConversionNote("Information", createNoteMessage("Added Drawing to Floor.", floor));
        floor.conversionNotes.add(conversionNote);
        floor = floorDao.update(floor);
        return floor;
    }

    public Floor removeDrawingFromFloor(String floorId) {
        Floor floor = floorDao.findById(floorId);
        floor.drawing = null;
        floor.isDrawingActive = false;
        Note conversionNote = createConversionNote("Information", createNoteMessage("Deleted drawing from Floor.", floor));
        floor.drawingName = null;
        floor.unitOfMeasure = null;
        floor.conversionNotes.clear();
        floor.conversionNotes.add(conversionNote);
        floor = floorDao.update(floor);

        // Remove discrepancies
        FloorPlanDiscrepancy floorPlanDiscrepancy = floorPlanDiscrepancyDao.findFloorPlanDiscrepancyByFloorId(floorId);
        if (Objects.nonNull(floorPlanDiscrepancy)) {
            floorPlanDiscrepancyDao.delete(floorPlanDiscrepancy);
        }
        return floor;
    }

    public Floor updateDrawingForFloor(String floorId, Attachment drawingRecord) {
        Floor floor = floorDao.findById(floorId);
        floor.conversionNotes.clear();
        floor.conversionNotes.add(createConversionNote("Information", createNoteMessage("Updated Drawing for Floor.", floor, drawingRecord.fileRef.uploadedFileName)));
        floor.drawing = drawingRecord;
        floor.drawingName = drawingRecord.fileRef.uploadedFileName;
        floor = floorDao.update(floor);
        return floor;
    }

    public Integer getMaxDrawingAttachmentSize() {
        Configuration config = configurationDao.getMaxDrawingAttachmentSize();
        return Integer.valueOf(config.value);
    }

    public Floor updateDrawingName(String floorId, String drawingName) {
        Floor floor = floorDao.findById(floorId);
        floor.conversionNotes.add(createConversionNote("Information", createNoteMessage("Updated Drawing Name for Floor.", floor)));
        floorDao.update(floor);
        floor.drawingName = drawingName;
        floor = floorDao.update(floor);
        return floor;
    }

    public StagingFloorPlan addFloorPlanForConversion(String floorId, StagingFloorPlan stagingFloorPlan) {
        Floor floor = floorDao.findById(floorId);
        floor.conversionNotes.add(createConversionNote("Information", createNoteMessage("Queuing Add Drawing to Floor.", floor, stagingFloorPlan.floorPlanToConvert.fileRef.uploadedFileName)));
        floorDao.update(floor);

        logger.info("[DXFConversion] addFloorPlanForConversion: inserting new staging floor plan record.");
        stagingFloorPlan.information
            .add(formatMessage("addFloorPlanForConversion(): created StagingFloorPlan record."));
        stagingFloorPlan.information
            .add(formatMessage("addFloorPlanForConversion(): Uploaded Filename: " + 
                                stagingFloorPlan.floorPlanToConvert.fileRef.uploadedFileName));
        return stagingFloorPlanDao.insert(stagingFloorPlan);
    }

    public StagingFloorPlan getStagingFloorPlanById(String stagingFloorPlanId) {
        return stagingFloorPlanDao.findById(stagingFloorPlanId);
    }

    public DrawingDashboardInfo getDrawingDashboardCounts() {
        DrawingDashboardInfo drawingDashboardInfo = new DrawingDashboardInfo();
        drawingDashboardInfo.activeFloorsWithFloorPlans = 0;
        drawingDashboardInfo.activeFloorsWithoutFloorPlans = 0;
        drawingDashboardInfo.activeFloorsWithOutdatedDiscrepancies = 0;
        drawingDashboardInfo.activeFloorsWithDatabaseDiscrepancies = 0;
        drawingDashboardInfo.activeFloorsWithFloorPlanDiscrepancies = 0;

        List<Floor> floors = floorDao.findByManagedByNode(getCurrentUser().currentOrgId);
        for (Floor floor : floors) {
            FloorPlanDiscrepancy floorPlanDiscrepancy = floorPlanDiscrepancyDao.findFloorPlanDiscrepancyByFloorId(floor.getId());

            if (floor.drawing != null) {
                drawingDashboardInfo.activeFloorsWithFloorPlans++;
            }

            if (floor.drawing == null) {
                drawingDashboardInfo.activeFloorsWithoutFloorPlans++;
            }

            if (floor.drawing != null && (floorPlanDiscrepancy == null || !Boolean.TRUE.equals(floorPlanDiscrepancy.isCurrent) )) {
                drawingDashboardInfo.activeFloorsWithOutdatedDiscrepancies++;
            }

            if (floor.drawing != null && floorPlanDiscrepancy != null) {
                boolean hasDatabaseDiscrepancies = false;
                boolean hasFloorPlanDiscrepancies = false;

                for (RoomDiscrepancy roomDiscrepancy : floorPlanDiscrepancy.roomDiscrepancies) {
                    if (roomDiscrepancy.discrepancyType.equals(ERoomDiscrepancyType.NOT_FOUND_IN_DATABASE.displayText)
                            || roomDiscrepancy.discrepancyType.equals(ERoomDiscrepancyType.SIZE_DIFFERENT.displayText)) {
                        hasDatabaseDiscrepancies = true;
                    } else if (roomDiscrepancy.discrepancyType.equals(ERoomDiscrepancyType.NOT_FOUND_IN_FLOOR_PLAN.displayText)) {
                        hasFloorPlanDiscrepancies = true;
                    }
                }

                if (hasDatabaseDiscrepancies) {
                    drawingDashboardInfo.activeFloorsWithDatabaseDiscrepancies++;
                }

                if (hasFloorPlanDiscrepancies) {
                    drawingDashboardInfo.activeFloorsWithFloorPlanDiscrepancies++;
                }
            }
        }
        return drawingDashboardInfo;
    }

    public FloorPlanDiscrepancy getDiscrepanciesForFloor(String floorId, String discrepancyType) {
        FloorPlanDiscrepancy floorPlanDiscrepancy = floorPlanDiscrepancyDao.findFloorPlanDiscrepancyByFloorId(floorId);

        if (floorPlanDiscrepancy != null) {
            Iterator<RoomDiscrepancy> roomDiscrepancyIterator = floorPlanDiscrepancy.roomDiscrepancies.iterator();

            if (discrepancyType != null) {
                while (roomDiscrepancyIterator.hasNext()) {
                    RoomDiscrepancy roomDiscrepancy = roomDiscrepancyIterator.next();

                    if (!discrepancyType.equals(roomDiscrepancy.discrepancyType)) {
                        roomDiscrepancyIterator.remove();
                    }
                }
            }
        }

        return floorPlanDiscrepancy;
    }

    public FloorPlanDiscrepancy findDiscrepanciesForFloor(String floorId, File svgFile, String discrepancyUser) {
        if (StringUtil.isBlankOrNull(discrepancyUser)) {
            discrepancyUser = getCurrentUser().fullName;
        }

        List<Space> databaseSpaces = roomDao.findRoomsByFloorId(floorId);
        List<Space> floorPlanSpaces = getRoomsFromDrawing(svgFile);

        List<RoomDiscrepancy> roomDiscrepancies = new ArrayList<>();

        processMultipleRoomAssignments(floorPlanSpaces, roomDiscrepancies);

        Iterator<Space> databaseRoomIterator = databaseSpaces.iterator();

        // Rooms that are in both the database and the floor plan
        while (databaseRoomIterator.hasNext()) {
            Space databaseRoom = databaseRoomIterator.next();

            if (databaseRoom.isRecordActive) {
                Iterator<Space> floorPlanRoomIterator = floorPlanSpaces.iterator();

                while (floorPlanRoomIterator.hasNext()) {
                    Space floorPlanRoom = floorPlanRoomIterator.next();

                    if (databaseRoom.identifier.equals(floorPlanRoom.identifier)) {
                        RoomDiscrepancy roomDiscrepancy = new RoomDiscrepancy();
                        roomDiscrepancy.roomNumber = databaseRoom.identifier;
                        roomDiscrepancy.localName = databaseRoom.localName;

                        int decimalPlaces = getFloorPlanDiscrepancyDecimalPlaces();
                        Double databaseArea = null;
                        Double databasePerimeter = null;
                        Double floorPlanArea = null;
                        Double floorPlanPerimeter = null;

                        if (databaseRoom.measurement != null) {
                            if (databaseRoom.measurement.size != null) {
                                roomDiscrepancy.databaseAreaUnit = databaseRoom.measurement.sizeUnit;
                                roomDiscrepancy.databaseArea = databaseRoom.measurement.size;
                                databaseArea = BigDecimal.valueOf(databaseRoom.measurement.size).setScale(decimalPlaces, RoundingMode.HALF_UP).doubleValue();
                            }

                            if (databaseRoom.measurement.perimeter != null) {
                                roomDiscrepancy.databasePerimeterUnit = databaseRoom.measurement.perimeterUnit;
                                roomDiscrepancy.databasePerimeter = databaseRoom.measurement.perimeter;
                                databasePerimeter = BigDecimal.valueOf(databaseRoom.measurement.perimeter).setScale(decimalPlaces, RoundingMode.HALF_UP).doubleValue();
                            }
                        }

                        if (floorPlanRoom.measurement != null) {
                            if (floorPlanRoom.measurement.size != null) {
                                roomDiscrepancy.floorPlanAreaUnit = floorPlanRoom.measurement.sizeUnit;
                                roomDiscrepancy.floorPlanArea = floorPlanRoom.measurement.size;
                                floorPlanArea = BigDecimal.valueOf(floorPlanRoom.measurement.size).setScale(decimalPlaces, RoundingMode.HALF_UP).doubleValue();
                            }

                            if (floorPlanRoom.measurement.perimeter != null) {
                                roomDiscrepancy.floorPlanPerimeterUnit = floorPlanRoom.measurement.perimeterUnit;
                                roomDiscrepancy.floorPlanPerimeter = floorPlanRoom.measurement.perimeter;
                                floorPlanPerimeter = BigDecimal.valueOf(floorPlanRoom.measurement.perimeter).setScale(decimalPlaces, RoundingMode.HALF_UP).doubleValue();
                            }
                        }

                        roomDiscrepancy.discrepancyType = "";
                        if (Objects.isNull(databaseArea) || Objects.isNull(databasePerimeter)) {
                            databasePerimeter = 0.0;
                            databaseArea = 0.0;
                            roomDiscrepancy.discrepancyType = ERoomDiscrepancyType.NOT_FOUND_IN_DATABASE.displayText;
                        }

                        if (Objects.isNull(floorPlanArea) || Objects.isNull(floorPlanPerimeter)) {
                            floorPlanArea = 0.0;
                            floorPlanPerimeter = 0.0;
                            roomDiscrepancy.discrepancyType = ERoomDiscrepancyType.NOT_FOUND_IN_FLOOR_PLAN.displayText;
                        }

                        if (StringUtil.isBlankOrNull(roomDiscrepancy.discrepancyType)) {
                            // Fortify Note: The finding for databaseArea and databasePerimeter should be suppressed.
                            //               If the discrepancyType is not set it means those values, as well as
                            //               floorPlanArea and floorPlanPerimeter will not be null.
                            if (!Objects.equals(databaseArea, floorPlanArea)
                                    || !Objects.equals(databasePerimeter, floorPlanPerimeter)) {
                                roomDiscrepancy.discrepancyType = ERoomDiscrepancyType.SIZE_DIFFERENT.displayText;
                                roomDiscrepancy.areaDifference = BigDecimal.valueOf(floorPlanArea - databaseArea).setScale(decimalPlaces, RoundingMode.HALF_UP).doubleValue();
                                roomDiscrepancy.perimeterDifference = BigDecimal.valueOf(floorPlanPerimeter - databasePerimeter).setScale(decimalPlaces, RoundingMode.HALF_UP).doubleValue();
                            } else {
                                roomDiscrepancy.discrepancyType = ERoomDiscrepancyType.NO_DISCREPANCY.displayText;
                            }
                        }

                        roomDiscrepancies.add(roomDiscrepancy);

                        floorPlanRoomIterator.remove();
                        databaseRoomIterator.remove();
                        break;
                    }
                }
            }
        }

        // Rooms that are in the database, but not in the floor plan
        for (Space databaseRoom : databaseSpaces) {
            if (databaseRoom.isRecordActive) {
                RoomDiscrepancy roomDiscrepancy = new RoomDiscrepancy();
                roomDiscrepancy.roomNumber = databaseRoom.identifier;
                roomDiscrepancy.localName = databaseRoom.localName;
                roomDiscrepancy.discrepancyType = ERoomDiscrepancyType.NOT_FOUND_IN_FLOOR_PLAN.displayText;
                roomDiscrepancy.databaseArea = databaseRoom.measurement.size;
                roomDiscrepancy.databasePerimeter = databaseRoom.measurement.perimeter;
                roomDiscrepancy.databaseAreaUnit = databaseRoom.measurement.sizeUnit;
                roomDiscrepancy.databasePerimeterUnit = databaseRoom.measurement.perimeterUnit;

                roomDiscrepancies.add(roomDiscrepancy);
            }
        }


        // Rooms that are in the floor plan, but not in the database
        for (Space floorPlanRoom : floorPlanSpaces) {
            RoomDiscrepancy roomDiscrepancy = new RoomDiscrepancy();
            roomDiscrepancy.roomNumber = floorPlanRoom.identifier;
            roomDiscrepancy.localName = floorPlanRoom.localName;
            roomDiscrepancy.discrepancyType = ERoomDiscrepancyType.NOT_FOUND_IN_DATABASE.displayText;
            roomDiscrepancy.floorPlanArea = floorPlanRoom.measurement.size;
            roomDiscrepancy.floorPlanPerimeter = floorPlanRoom.measurement.perimeter;
            roomDiscrepancy.floorPlanAreaUnit = floorPlanRoom.measurement.sizeUnit;
            roomDiscrepancy.floorPlanPerimeterUnit = floorPlanRoom.measurement.perimeterUnit;

            roomDiscrepancies.add(roomDiscrepancy);
        }

        FloorPlanDiscrepancy floorPlanDiscrepancy = floorPlanDiscrepancyDao.findFloorPlanDiscrepancyByFloorId(floorId);
        if (floorPlanDiscrepancy == null) {
            floorPlanDiscrepancy = new FloorPlanDiscrepancy();
            floorPlanDiscrepancy.floorId = floorId;
            floorPlanDiscrepancy.roomDiscrepancies = roomDiscrepancies;
            floorPlanDiscrepancy.isCurrent = true;
            floorPlanDiscrepancy.discrepancyDate = new Date();
            floorPlanDiscrepancy.discrepancyUser = discrepancyUser;
            floorPlanDiscrepancyDao.insert(floorPlanDiscrepancy);
        } else {
            floorPlanDiscrepancy.roomDiscrepancies = roomDiscrepancies;
            floorPlanDiscrepancy.isCurrent = true;
            floorPlanDiscrepancy.discrepancyDate = new Date();
            floorPlanDiscrepancy.discrepancyUser = discrepancyUser;
            floorPlanDiscrepancyDao.update(floorPlanDiscrepancy);
        }

        return floorPlanDiscrepancy;
    }


    public FloorPlanDiscrepancy acceptSizeDiscrepancies(FloorPlanDiscrepancy floorPlanDiscrepancy, File svgFile) {
        List<Space> databaseRooms = roomDao.findRoomsByFloorId(floorPlanDiscrepancy.floorId);

        for (RoomDiscrepancy roomDiscrepancy : floorPlanDiscrepancy.roomDiscrepancies) {
            for (Space databaseRoom : databaseRooms) {
                if (roomDiscrepancy.roomNumber.equals(databaseRoom.identifier) &&
                        roomDiscrepancy.discrepancyType.equals(ERoomDiscrepancyType.SIZE_DIFFERENT.displayText)) {
                    if (roomDiscrepancy.floorPlanArea != null) {
                        databaseRoom.measurement.size = roomDiscrepancy.floorPlanArea;
                    }

                    if (roomDiscrepancy.floorPlanPerimeter != null) {
                        databaseRoom.measurement.perimeter = roomDiscrepancy.floorPlanPerimeter;
                    }

                    roomDao.update(databaseRoom);
                }
            }
        }

        return findDiscrepanciesForFloor(floorPlanDiscrepancy.floorId, svgFile, null);
    }

    private int getFloorPlanDiscrepancyDecimalPlaces() {
        Configuration config = configurationDao.getConfigProperty("floorPlanDiscrepancyDecimalPlaces");
        return Integer.parseInt(config.value);
    }

    public StagingFloorPlan addProcessingInformation(String stagingFloorPlanId, String logMessage) {
        return stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, logMessage);
    }

    public Integer deleteStagingFloorPlan(String stagingFloorPlanId) {
        assignConversionNotesToFloor(stagingFloorPlanId);
        stagingFloorPlanDao.deleteById(stagingFloorPlanId);
        return 1;
    }

    public Integer assignConversionNotesToFloor(String stagingFloorPlanId) {
        StagingFloorPlan sfp = stagingFloorPlanDao.findById(stagingFloorPlanId);
        Floor f = floorDao.findById(sfp.floorRef.id);

        if (sfp.information.size() > 0) {
            Note conversionNote = createConversionNote("Information", sfp.information);
            f.conversionNotes.add(conversionNote);
            floorDao.update(f);
        }
        if (sfp.warnings.size() > 0) {
            Note conversionNote = createConversionNote("Warnings", sfp.warnings);
            f.conversionNotes.add(conversionNote);
            floorDao.update(f);
        }
        if (sfp.errors.size() > 0) {
            Note conversionNote = createConversionNote("Errors", sfp.errors);
            f.conversionNotes.add(conversionNote);
            floorDao.update(f);
        }
        if (sfp.diagnostics.size() > 0) {
            Note conversionNote = createConversionNote("Diagnostics", sfp.diagnostics);
            f.conversionNotes.add(conversionNote);
            floorDao.update(f);
        }
        return 1;
    }

    public List<Floor> getFloorsWithFloorPlans() {
        return floorDao.findFloorsWithDrawingsByManagedByNode(getCurrentUser().currentOrgId);
    }

    public List<Floor> getFloorsWithoutFloorPlans() {
        return floorDao.findFloorsWithoutDrawingsByManagedByNode(getCurrentUser().currentOrgId);
    }

    public List<Floor> getFloorsWithOutdatedDiscrepancies() {
        List<Floor> floors = getFloorsWithFloorPlans();
        List<Floor> results = new ArrayList<>();

        for (Floor floor : floors) {
            FloorPlanDiscrepancy floorPlanDiscrepancy = floorPlanDiscrepancyDao.findFloorPlanDiscrepancyByFloorId(floor.getId());

            if (floorPlanDiscrepancy == null || !Boolean.TRUE.equals(floorPlanDiscrepancy.isCurrent) ) {
                results.add(floor);
            }
        }

        return results;
    }

    public List<Floor> getFloorsWithDiscrepancyTypes(List<String> discrepancyTypes) {
        List<Floor> floors = getFloorsWithFloorPlans();
        List<Floor> results = new ArrayList<>();

        for (Floor floor : floors) {
            FloorPlanDiscrepancy floorPlanDiscrepancy = floorPlanDiscrepancyDao.findFloorPlanDiscrepancyByFloorId(floor.getId());

            if (floorPlanDiscrepancy != null) {
                for (RoomDiscrepancy roomDiscrepancy : floorPlanDiscrepancy.roomDiscrepancies) {
                    if (discrepancyTypes.contains(roomDiscrepancy.discrepancyType)) {
                        results.add(floor);
                        break;
                    }
                }
            }
        }

        return results;
    }

    public List<Space> getRoomsFromDrawing(File svgFile) {
        DxfToSvgConversionConfiguration config = conversionConfigurationManager.loadConversionConfiguration();
        return floorPlanSvgUtility.getRoomInformationFromSvg(svgFile, config);
    }

    private Note createConversionNote(String section, List<String> notes) {
        Note conversionNote = new Note();
        conversionNote.dateCreated = new Date();
        conversionNote.dateModified = new Date();
        conversionNote.section = section;
        String userName = this.getUserName();
        String[] parts = userName.split(",");
        conversionNote.firstName = (parts.length > 1) ? parts[1] : null;
        conversionNote.lastName = parts[0];
        conversionNote.userId = this.getCurrentUser().id;
        conversionNote.noteId = UUID.randomUUID().toString();
        conversionNote.noteText = String.join("\r\n", notes);
        return conversionNote;
    }


    private List<String> createNoteMessage(String message, Floor floor) {
        List<String> messageList = new ArrayList<>();
        messageList.add(message);
        messageList.add("  Floor: " + floor.identifier + " - " + floor.name);
        messageList.add("  Drawing: " + floor.drawingName);
        return messageList;
    }

    private List<String> createNoteMessage(String message, Floor floor, String drawingName) {
        List<String> messageList = new ArrayList<>();
        messageList.add(message);
        messageList.add("  Floor: " + floor.identifier + " - " + floor.name);
        messageList.add("  Drawing: " + drawingName);
        return messageList;
    }

    private String formatMessage(String message) {
        return DateUtil.getFriendlyDateTimeString(new Date()) + " " + message + "\r\n";
    }

    protected void processMultipleRoomAssignments(List<Space> floorPlanSpaces, 
                                                  List<RoomDiscrepancy> roomDiscrepancies) {
        Iterator<Space> floorPlanRoomIterator = floorPlanSpaces.iterator();

        while (floorPlanRoomIterator.hasNext()) {
            Space floorPlanRoom = floorPlanRoomIterator.next();
            if ((Objects.nonNull(floorPlanRoom.identifier)) &&
                (Objects.nonNull(floorPlanRoom.localName))) {
                if (floorPlanRoom.identifier.contains(";")) {
                    addMultipleRoomDiscrepancies(floorPlanRoom, roomDiscrepancies);
                    floorPlanRoomIterator.remove();
                }
            }
        }
    }

    protected void addMultipleRoomDiscrepancies(Space floorPlanRoom, List<RoomDiscrepancy> roomDiscrepancies) {
        String[] roomNumbers = floorPlanRoom.identifier.split(";");
        String[] roomNames = floorPlanRoom.localName.split(";");
        for (int i = 0; i < roomNumbers.length; i++) {
            RoomDiscrepancy discrepancy = new RoomDiscrepancy();
            discrepancy.roomNumber = roomNumbers[i];
            if (roomNames.length > i) {
                discrepancy.localName = roomNames[i];
            } else {
                discrepancy.localName = null;
            }
            discrepancy.discrepancyType = ERoomDiscrepancyType.UNRESOLVED_ROOMS_IN_FLOOR_PLAN.displayText;
            discrepancy.floorPlanArea = floorPlanRoom.measurement.size;
            discrepancy.floorPlanPerimeter = floorPlanRoom.measurement.perimeter;
            discrepancy.floorPlanAreaUnit = floorPlanRoom.measurement.sizeUnit;
            discrepancy.floorPlanPerimeterUnit = floorPlanRoom.measurement.perimeterUnit;
            roomDiscrepancies.add(discrepancy);
        }
    }
}

