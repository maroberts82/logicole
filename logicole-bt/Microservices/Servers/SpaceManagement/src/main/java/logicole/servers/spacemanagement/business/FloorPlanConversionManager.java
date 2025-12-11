package logicole.servers.spacemanagement.business;

import com.google.common.io.Files;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.space.staging.ConversionEmailWrapper;
import logicole.common.datamodels.space.staging.EFloorPlanConversionStatus;
import logicole.common.datamodels.space.staging.StagingFloorPlan;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.FloorPlanSvgUtility;
import logicole.servers.spacemanagement.business.conversion.SvgUtility;
import logicole.servers.spacemanagement.business.conversion.converters.DxfToSvgConverter;
import logicole.servers.spacemanagement.business.conversion.converters.IConversionMessageCallback;
import logicole.servers.spacemanagement.business.conversion.models.DxfDocument;
import logicole.servers.spacemanagement.business.conversion.models.DxfToSvgConversionConfiguration;
import logicole.servers.spacemanagement.dao.StagingFloorPlanDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@ApplicationScoped
public class FloorPlanConversionManager extends BaseManager implements IConversionMessageCallback {

    private static final String FROM_ADDRESS = "LogiCole-AutomatedEmail@DoNotReply";

    @Inject
    private SpaceManager spaceManager;
    @Inject
    private StagingFloorPlanDao stagingFloorPlanDao;
    @Inject
    private FloorPlanSvgUtility floorPlanSvgUtility;
    @Inject
    private DxfParser dxfParser;
    @Inject
    private ConversionConfigurationManager conversionConfigurationManager;
    @Inject
    private FileUtil fileUtil;
    @Inject
    private DrawingManager drawingManager;

    private String stagingFloorPlanId;

    public String convertDxfToSvg(String tempDirectory, String dxfFileName, String stagingFloorPlanId) {
        String svgFileName = null;
        try {
            stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, "Running Conversion Process.");
            svgFileName = runConversion(tempDirectory, dxfFileName, stagingFloorPlanId);
            return svgFileName;
        } catch (IOException | ApplicationException | ParserConfigurationException | TransformerException ex) {
            String message = "ERROR in convertDxfToSvg: " + ex.getMessage();
            stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, message);
            stagingFloorPlanDao.updateStatus(stagingFloorPlanId, EFloorPlanConversionStatus.CONVERSION_ERROR);

            if (!StringUtil.isEmptyOrNull(svgFileName)) {
                File svg = new File(svgFileName);
                if (svg.exists()) {
                    boolean fileIsDeleted = svg.delete();
                    if (Boolean.FALSE.equals(fileIsDeleted)) {
                        throw new ApplicationException(String.format("Unable to delete SVG file - %s", ex.getMessage()));
                    }
                }
            }
            processException(stagingFloorPlanId, ex);
            drawingManager.assignConversionNotesToFloor(stagingFloorPlanId);
            throw new ApplicationException(message, ex);
        }
    }

    public EmailMessage getConversionEmailNotification(ConversionEmailWrapper emailWrapper) throws IOException {
        EmailMessage emailMessage = new EmailMessage();
        String emailBodyString = "";

        EDateFormat dateFormat = EDateFormat.FRIENDLY;

        try {
            emailBodyString = fileUtil.getClasspathFileString(emailWrapper.notificationType.fileName);
            emailBodyString = emailBodyString.replace("@USER_NAME", emailWrapper.uploadedByUserName);
            emailBodyString = emailBodyString.replace("@UPLOADED_FILENAME", emailWrapper.uploadedFileName);
            emailBodyString = emailBodyString.replace("@UPLOAD_DATE", dateFormat.format(emailWrapper.uploadedDateTime));
            if (ENotificationType.FLOOR_PLAN_CONVERSION_SUCCEEDED ==  emailWrapper.notificationType) {
                emailBodyString = emailBodyString.replace("@CONVERTED_FILENAME", emailWrapper.convertedFileName);
            }

            emailMessage.from = FROM_ADDRESS;
            emailMessage.to.add(emailWrapper.uploadedByUserEmail);
            emailMessage.subject = emailWrapper.notificationType.subject;

            emailMessage.body = emailBodyString;
        } catch (Exception e) {
            throw new ApplicationException("Failed to generate email notification for loadRoomFromDmlssRequest: ", e);
        }
        return emailMessage;
    }

    protected String runConversion(String tempDirectory, String dxfFileName, String stagingFloorPlanId) throws IOException, TransformerException, ParserConfigurationException {
        StagingFloorPlan stagingFloorPlan = stagingFloorPlanDao.updateStatus(stagingFloorPlanId, EFloorPlanConversionStatus.CONVERTING);

        String uploadedFileName = stagingFloorPlan.floorPlanToConvert.fileRef.uploadedFileName;
        String extension = Files.getFileExtension(uploadedFileName);
        String svgFilename = uploadedFileName.substring(0, uploadedFileName.length() - (extension.length() + 1)) + ".svg";
        File convertedFile = Paths.get(tempDirectory, svgFilename).toFile();
        this.stagingFloorPlanId = stagingFloorPlanId;

        DxfToSvgConverter converter = new DxfToSvgConverter();
        stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, "Parsing Uploaded DXF File: " + dxfFileName);
        DxfDocument dxfDoc = null;
        try {
            dxfDoc = dxfParser.parseFile(dxfFileName, this);
        } catch (Exception ex) {
            stagingFloorPlanDao.addErrorMessage(stagingFloorPlanId, "An error occurred parsing the uploaded DXF file.");
            processException(stagingFloorPlanId, ex);
            throw ex;
        }

        stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, "Converting to SVG File: " + convertedFile.getAbsolutePath());
        String buffer = null;
        try {
            DxfToSvgConversionConfiguration config = conversionConfigurationManager.loadConversionConfiguration();
            buffer = converter.convertDxfToSvg(dxfDoc, convertedFile.getAbsolutePath(), config, this);
        } catch (Exception ex) {
            stagingFloorPlanDao.addErrorMessage(stagingFloorPlanId, "An error occurred building the SVG file.");
            processException(stagingFloorPlanId, ex);
            throw ex;
        }

        stagingFloorPlanDao.addConversionHistory(stagingFloorPlanId, convertedFile.getAbsolutePath());
        if (buffer != null) {
            stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, "Conversion succeeded.");
            stagingFloorPlanDao.updateStatus(stagingFloorPlanId, EFloorPlanConversionStatus.CONVERTED);
            stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, "Writing " + buffer.length() +
                    " bytes to temp file " + convertedFile.getAbsolutePath());
            setFloorPlanUnitOfMeasure(stagingFloorPlanId, dxfDoc);
            return convertedFile.getAbsolutePath();
        } else {
            stagingFloorPlanDao.addErrorMessage(stagingFloorPlanId, "An error occurred building the SVG file.");
            stagingFloorPlanDao.updateStatus(stagingFloorPlanId, EFloorPlanConversionStatus.CONVERSION_ERROR);
            return null;
        }
    }

    protected void setFloorPlanUnitOfMeasure(String stagingFloorPlanId, DxfDocument dxfDoc) {
        SvgUtility svgUtility = new SvgUtility();
        boolean drawingIsInImperialUnits = svgUtility.drawingUnitIsImperialUnits(dxfDoc);
        String unitOfMeasure = (drawingIsInImperialUnits) ? "Feet" : "Meters";
        information("Setting floor plan unit of measure to " + unitOfMeasure);
        stagingFloorPlanDao.updateUnitOfMeasure(stagingFloorPlanId, unitOfMeasure);
    }

    protected void processException(String stagingFloorPlanId, Exception ex) {
        String errorMessage = "ERROR: " + ExceptionUtility.createExceptionErrorMessage(ex);
        stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, errorMessage);
        stagingFloorPlanDao.addDiagnosticMessage(stagingFloorPlanId, errorMessage);
        stagingFloorPlanDao.updateStatus(stagingFloorPlanId, EFloorPlanConversionStatus.CONVERSION_ERROR);
    }

    @Override
    public void information(String message) {
        stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, message);
        stagingFloorPlanDao.addInformationMessage(stagingFloorPlanId, message);
    }

    @Override
    public void warning(String message) {
        stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, message);
        stagingFloorPlanDao.addWarningMessage(stagingFloorPlanId, message);
    }

    @Override
    public void error(String message) {
        stagingFloorPlanDao.addProcessingInformation(stagingFloorPlanId, message);
        stagingFloorPlanDao.addErrorMessage(stagingFloorPlanId, message);
    }
}
