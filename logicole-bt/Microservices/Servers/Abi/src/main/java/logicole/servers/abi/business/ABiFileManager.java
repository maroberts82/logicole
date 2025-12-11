package logicole.servers.abi.business;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import logicole.common.datamodels.abi.WordSubstitution;
import logicole.common.datamodels.abi.delta.GHXRecord;
import logicole.common.datamodels.abi.delta.ScriptProRecord;
import logicole.common.datamodels.abi.staging.EABiUploadType;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.types.StagingRequestType;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
import logicole.servers.abi.dao.WordSubstitutionDao;
import logicole.servers.abi.dao.staging.AbiTaskHistoryDao;
import org.apache.commons.io.FilenameUtils;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class ABiFileManager extends BaseManager {

    private static final String PATH_DELIMITER = File.separator;

    @Inject
    private ABiConfigurationManager abiConfigurationManager;
    @Inject
    private TabSeparatedValueToJsonConverter tabSeparatedValueToJsonConverter;
    @Inject
    private AbiTaskHistoryManager aBiTaskHistoryManager;
    @Inject
    private AbiTaskHistoryDao abiTaskHistoryDao;
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private WordSubstitutionDao wordSubstitutionDao;

    private enum capitalizationType {
        TITLE,
        UPPER,
        LOWER
    }

    private static final String TO_JSON = "' to JSON.";
    private static final String ABI_FILE_UPLOAD = "ABiFileUpload";

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = abiTaskHistoryDao;
    }

    public void convertItemResearchTsvToJson(String uploadedFilename, String tempFileName, boolean changeToProperCase) throws IOException, ApplicationException {
        try {
            boolean isAlreadyJson = isJsonFile(tempFileName);
            if (!isAlreadyJson) {
                String backupFile = tempFileName + ".tsv";
                Files.move(Paths.get(tempFileName), Paths.get(backupFile), StandardCopyOption.REPLACE_EXISTING);


                //convert in the normal way
                tabSeparatedValueToJsonConverter.convertItemResearch(backupFile, tempFileName, changeToProperCase);

                logUploadMessage("Converted Tab Separated Value file '" + uploadedFilename + TO_JSON);
                Files.deleteIfExists(Paths.get(backupFile));
            } else {
                logUploadMessage("File '" + uploadedFilename + "' is already in JSON format and does not require conversion.");
            }
        } catch (IOException ioe) {
            logUploadError("An error occurred while attempting to convert file '" + uploadedFilename + TO_JSON, ioe);
            throw ioe;
        }
    }
    public void convertTsvToJson(String uploadedFilename, String tempFileName, boolean changeToProperCase) throws IOException, ApplicationException {
        try {
            boolean isAlreadyJson = isJsonFile(tempFileName);
            if (!isAlreadyJson) {
                String backupFile = tempFileName + ".tsv";
                Files.move(Paths.get(tempFileName), Paths.get(backupFile), StandardCopyOption.REPLACE_EXISTING);
                tabSeparatedValueToJsonConverter.convert(backupFile, tempFileName, changeToProperCase);
                logUploadMessage("Converted Tab Separated Value file '" + uploadedFilename + TO_JSON);
                Files.deleteIfExists(Paths.get(backupFile));
            } else {
                logUploadMessage("File '" + uploadedFilename + "' is already in JSON format and does not require conversion.");
            }
        } catch (IOException ioe) {
            logUploadError("An error occurred while attempting to convert file '" + uploadedFilename + TO_JSON, ioe);
            throw ioe;
        }
    }

    public void convertGhxTsvToJson(StagingRequestQueueRecord requestRecord, boolean changeToProperCase) throws IOException {
        String uploadedFilename = requestRecord.argumentList.get(0);
        try {
            String unmanagedPath = abiConfigurationManager.getUnmanagedPath();
            String ghxExtractUploadRelativePath = abiConfigurationManager.getGhxExtractUploadRelativePath();
            String outputFile = unmanagedPath + ghxExtractUploadRelativePath;

            Path outputPathFilename = Paths.get(outputFile + PATH_DELIMITER + "new_" + uploadedFilename);
            Path inputPathFilename = Paths.get(outputFile + PATH_DELIMITER + uploadedFilename);

            tabSeparatedValueToJsonConverter.convert(inputPathFilename.toString(), outputPathFilename.toString(), changeToProperCase);

            logUploadMessage("Converted Tab Separated Value file '" + uploadedFilename + TO_JSON);
            Files.deleteIfExists(inputPathFilename);

        } catch (IOException ioe) {
            logUploadError("An error occurred while attempting to convert file '" + uploadedFilename + TO_JSON, ioe);
            throw ioe;
        }
    }

    public void logUploadMessage(String message) {
        aBiTaskHistoryManager.info(ABI_FILE_UPLOAD, null, message);
        logger.info(message);
    }

    public void logUploadError(String message, Exception ex) {
        if (ex == null) {
            aBiTaskHistoryManager.error(ABI_FILE_UPLOAD, null, message);
            this.logger.error(message);
        } else {
            message = message + "  ERROR: " + ex.getMessage();
            aBiTaskHistoryManager.error(ABI_FILE_UPLOAD, null, message, ex);
            this.logger.error(message, ex);
        }
    }

    public String generateTempFilename(String prefix, String extension) throws ApplicationException {
        if (StringUtil.isEmptyOrNull(extension)) {
            extension = "txt";
        }
        if (extension.startsWith(".")) {
            extension = extension.substring(1);
        }
        String dateString = EDateTimeFormat.DATE_TIME_PATTERN_DDMMMYYY_WITH_MILLISECONDS.format(Calendar.getInstance().getTime());
        String baseName = "\\" + prefix + "." + dateString + "." + extension;
        String tempDirName = abiConfigurationManager.getConfigurationByName("abiTempDirectory").value;

        validateDirectory(tempDirName);
        String filename = tempDirName + baseName;
        filename = FilenameUtils.normalize(filename);
        return filename;
    }

    public Integer deleteUploadHistory() {
        return abiTaskHistoryDao.deleteEntriesForCategory(ABI_FILE_UPLOAD);
    }

    public void deleteConvertedFile(StagingRequestQueueRecord requestRecord) {
        String uploadedFilename = requestRecord.argumentList.get(0);
        String outputFile = abiConfigurationManager.getUnmanagedPath() + abiConfigurationManager.getGhxExtractUploadRelativePath();
        Path inputPathFilename;
        if (requestRecord.requestType.equals(StagingRequestType.PROCESS_SCRIPT_PRO_UPLOAD)) {
            inputPathFilename = Paths.get(outputFile + PATH_DELIMITER + uploadedFilename);
        } else {
            inputPathFilename = Paths.get(outputFile + PATH_DELIMITER + "new_" + uploadedFilename);
        }
        try {
            Files.deleteIfExists(inputPathFilename);
        } catch (IOException e) {
            logUploadError("Could not delete converted GHX file: " + inputPathFilename, e);
        }
    }

    public boolean validateScriptProUploadFile(String uploadedFileName, String tempFileName) throws ApplicationException {
        boolean isValid = false;
        if (isJsonFile(tempFileName)) {
            logUploadMessage("Validation succeeded: uploaded file " + uploadedFileName + " is a valid JSON file.");
            isValid = true;
        }
        return isValid;
    }

    public FileManager processDataUpdateUploadFile(EABiUploadType abiUploadType, String uploadedFileName, String tempFileName) throws ApplicationException, IOException {
        boolean isValidUploadFile = true;
        switch (abiUploadType) {
            case PACKAGING_WORKSHEET:
            case STAGING_EDITING_SPREADSHEET:
            case ECRI:
                break;
            case HCPCS_IMPLANT:
            case COMMODITY_TYPE:
            case GENERIC_ID_UNSPSC_MAP:
            case MMC_NSN_MAP:
                this.convertTsvToJson(uploadedFileName, tempFileName, false);
                break;
            case ITEM_RESEARCH:
                this.convertItemResearchTsvToJson(uploadedFileName, tempFileName, true);
                break;
            default:
                isValidUploadFile = false;
                break;
        }
        FileManager fmf = new FileManager();
        fmf.uploadDateTime = new Date();
        fmf.uploadedFileName = uploadedFileName;

        // NOTE: Convert fileSize to KB because that is what the FileMangler service does internally.
        long actualSize = Files.size(Paths.get(tempFileName));
        fmf.fileSize = (long) Math.ceil((double) actualSize / 1024);

        fmf.uploadedBy = this.getCurrentUser().pkiDn;
        fmf.isManaged = false;
        // send a message to start processing this file
        if (isValidUploadFile) {
            abiStagingManager.processDataUploadFile(abiUploadType, tempFileName);
        }
        return fmf;
    }

    private String getFormattedWord(String givenWord, capitalizationType defaultCase) {
        // look for a defined whole-word substitute:
        String word = getSubstituteText(givenWord);
        if (StringUtil.isEmptyOrNull(word)) {
            // if there's no substitute, apply the default capitalization:
            switch (defaultCase) {
                case TITLE:
                    return StringUtil.toDisplayCase(givenWord);
                case UPPER:
                    return givenWord.toUpperCase();
                case LOWER:
                    return givenWord.toLowerCase();
                default:
                    break;
            }

            return givenWord;
        }

        return word;
    }

    private String getSubstituteText(String searchWord) {
        String substituteText = null;
        if (searchWord != null) {
            WordSubstitution substitute = wordSubstitutionDao.getBySearchWord(searchWord.toUpperCase());
            if (substitute != null) {
                substituteText = substitute.replacementWord;
            }
        }
        return substituteText;
    }

    public String getFormattedTextTitle(String givenText) {
        return getFormattedText(givenText, capitalizationType.TITLE);
    }

    public String getFormattedTextLower(String givenText) {
        return getFormattedText(givenText, capitalizationType.LOWER);
    }

    private String getFormattedText(String givenText, capitalizationType defaultCase) {
        StringBuilder sb = new StringBuilder(100);

        // 1. Break full given value into "WORDS" based on whitespace.
        String[] words = givenText.split("\\s+");
        for (String word : words) {
            String sub = getSubstituteText(word);
            if (StringUtil.isEmptyOrNull(sub)) {
                StringBuilder sbPart = new StringBuilder(100);
                String part;
                // A formal substitute for the full String wasn't found, so let's check a few more things...
                // 2. Interrogate the WORD to make sure it doesn't contain portions that should be treated separately.
                // 2.a - does it contain a number or special character?
                Pattern p = Pattern.compile("[^a-zA-Z]+");
                Matcher m = p.matcher(word);
                int readProgress = 0;
                int posEnd = 0;
                int posStart = 0;

                while (m.find(readProgress)) {
                    posStart = m.start();
                    posEnd = m.end();

                    if (posStart > readProgress) {
                        part = word.substring(readProgress, posStart);
                        sbPart.append(getFormattedWord(part, defaultCase));
                    }

                    part = word.substring(posStart, posEnd);

                    sbPart.append(getFormattedWord(part, defaultCase));
                    readProgress = posEnd;
                }
                if (posEnd < word.length()) {
                    part = word.substring(posEnd);
                    sbPart.append(getFormattedWord(part, defaultCase));
                }
                sub = sbPart.toString();
            }

            // evaluate sub a little further before concatenating to the main String.
            // does the word end with a possessive?
            Pattern p = Pattern.compile("'S$");
            Matcher m = p.matcher(sub);

            if (m.find()) {
                sub = m.replaceAll("'s");
            }

            sb.append(sub).append(" ");
        }

        // capitalize first char always
        sb.replace(0, 1, sb.substring(0, 1).toUpperCase());

        return sb.toString().trim();
    }


    private boolean isJsonFile(String filename) throws ApplicationException {
        boolean isJsonFile = false;

        try (FileInputStream fs = new FileInputStream(filename)) {
            isJsonFile = isJsonFile(fs);
        } catch (FileNotFoundException e) {
            throw new ApplicationException("File does not exist.", e);
        } catch (IOException e) {
            throw new ApplicationException("Error reading file.", e);
        }
        return isJsonFile;
    }

    private boolean isJsonFile(FileInputStream fs) {
        boolean isJsonFile;
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.readTree(fs);
            isJsonFile = true;
        } catch (IOException e) {
            isJsonFile = false;
        }
        return isJsonFile;
    }

    private void validateDirectory(String tempDirectory) throws ApplicationException {
        Path tempDirPath = Paths.get(tempDirectory);
        if ((!tempDirPath.toFile().exists()) || (!tempDirPath.toFile().isDirectory())) {
            throw new ApplicationException("ENVIRONMENT ERROR: ABi Temp Directory '" + tempDirectory + "' does not exist." +
                    "Check File Shares and JBoss modules/conf/main/properties/config.properties" +
                    "Configuration File.");
        }
    }

    public List<GHXRecord> convertJsonToGHXObject(StagingRequestQueueRecord requestRecord) {
        List<GHXRecord> records = new ArrayList<>();

        String uploadedFilename = requestRecord.argumentList.get(0);
        String newFile = abiConfigurationManager.getUnmanagedPath() + abiConfigurationManager.getGhxExtractUploadRelativePath();

        Path file = Paths.get(newFile + PATH_DELIMITER + "new_" + uploadedFilename);
        File f = file.toFile();

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            records = objectMapper.readValue(f, new TypeReference<>() {
            });

            if (!records.isEmpty()) {
                logUploadMessage("Parsed Json record into individual GHX records.  Number of GHX records: " + records.size());
            }

        } catch (FileNotFoundException e) {
            logUploadError("File could not be found to convert.   Looking for " + uploadedFilename, e);
        } catch (JsonParseException | JsonMappingException e) {
            logUploadError("An error occurred while attempting to parse '" + uploadedFilename + "' to GHX Object.", e);
        } catch (IOException e) {
            logUploadError("File could not be converted into GHX.   File:  " + uploadedFilename, e);
        }

        return records;
    }

    public List<ScriptProRecord> convertJsonToScriptProObject(StagingRequestQueueRecord requestRecord) {
        List<ScriptProRecord> records = new ArrayList<>();

        String uploadedFilename = requestRecord.argumentList.get(0);
        String newFile = abiConfigurationManager.getUnmanagedPath() + abiConfigurationManager.getScriptProExtractUploadRelativePath();

        Path file = Paths.get(newFile + PATH_DELIMITER + uploadedFilename);
        File f = file.toFile();

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            records = objectMapper.readValue(f, new TypeReference<>() {
            });

            if (!records.isEmpty()) {
                logUploadMessage("Parsed Json record into individual ScriptPro records.  Number of ScriptPro records: " + records.size());
            }

        } catch (FileNotFoundException e) {
            logUploadError("File could not be found to convert.   Looking for " + uploadedFilename, e);
        } catch (JsonParseException | JsonMappingException e) {
            logUploadError("An error occurred while attempting to parse '" + uploadedFilename + "' to ScriptPro Object.", e);
        } catch (IOException e) {
            logUploadError("File could not be converted into ScriptPro.   File:  " + uploadedFilename, e);
        }
        return records;
    }
}
