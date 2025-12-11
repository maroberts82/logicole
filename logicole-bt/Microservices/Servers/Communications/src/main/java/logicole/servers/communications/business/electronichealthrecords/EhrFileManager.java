package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import org.apache.commons.io.FilenameUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Calendar;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrFileManager extends BaseManager {
    @Inject
    private ConfigurationManager configurationManager;

    public String generateTempFilename(String prefix, String extension) throws ApplicationException {
        if (StringUtil.isEmptyOrNull(extension)) {
            extension = "txt";
        }
        if (extension.startsWith(".")) {
            extension = extension.substring(1);
        }

        String dateString = EDateTimeFormat.DATE_TIME_PATTERN_DDMMMYYY_WITH_MILLISECONDS.format(Calendar.getInstance().getTime());
        String baseName = "\\" + prefix + "." + dateString + "." + extension;
        String tempDirName = configurationManager.getEhrTempDirectory();

        validateDirectory(tempDirName);
        String filename = tempDirName + baseName;
        filename = FilenameUtils.normalize(filename);

        return filename;
    }

    protected void validateDirectory(String tempDirectory) throws ApplicationException {
        Path tempDirPath = Paths.get(tempDirectory);

        if ((!Files.exists(tempDirPath)) || (!Files.isDirectory(tempDirPath))) {
            try {
                Files.createDirectories(tempDirPath);
            } catch (IOException e) {
                throw new ApplicationException("Could not create directory " + tempDirectory);
            }
            if ((!Files.exists(tempDirPath)) || (!Files.isDirectory(tempDirPath))) {
                throw new ApplicationException("ENVIRONMENT ERROR: Ehr Temp Directory '" + tempDirectory + "' does not exist." +
                        "Check File Shares and JBOSS modules/conf/main/properties/config.properties" +
                        "Configuration File.");
            }
        }
    }
}
