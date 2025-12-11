package logicole.common.general.util;

import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import org.apache.commons.io.FilenameUtils;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FileUtil {

    public List<String> getClasspathFileLines(String fileName) throws IOException {
        List<String> fileLines = null;
        ClassLoader contextClassLoader = Objects.requireNonNull(Thread.currentThread().getContextClassLoader(), "No Context Class loader was identified");
        try (InputStream inStream = contextClassLoader.getResourceAsStream(fileName)) {
            if (inStream == null) {
                throw new FileNotFoundException(fileName);
            }
            fileLines = getFileLines(inStream);
        }
        return fileLines;
    }

    public String getClasspathFileString(String fileName) throws IOException {
        List<String> fileLines = getClasspathFileLines(fileName);
        return String.join(" ", fileLines);
    }

    private List<String> getFileLines(InputStream stream) throws IOException {
        List<String> lines = null;
        if (stream != null) {
            lines = new ArrayList<>();
            BufferedReader bufRead = new BufferedReader(new InputStreamReader(stream));
            String line;
            while ((line = bufRead.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    public String base64EncodeString(byte[] byteArray) {
        return Base64.getEncoder().encodeToString(byteArray);
    }

    public String base64DecodeString(String base64EncodedString) {
        byte[] data = Base64.getDecoder().decode(base64EncodedString);
        return new String(data, StandardCharsets.UTF_8);
    }

    public String generateTempFilename(String prefix, String extension, String tempDirName) throws
            ApplicationException {
        return generateTempFilename(prefix, extension, tempDirName,
                ".", EDateTimeFormat.DATE_TIME_PATTERN_DDMMMYYY_WITH_MILLISECONDS);
    }

    public String generateTempFilename(String prefix, String extension, String tempDirName,
                                       String prefixAndDateSeparator, EDateTimeFormat dateTimeFormat) throws
            ApplicationException {
        if (StringUtil.isEmptyOrNull(extension)) {
            extension = "txt";
        }
        if (extension.startsWith(".")) {
            extension = extension.substring(1);
        }

        String dateString = dateTimeFormat.format(Calendar.getInstance().getTime());
        String baseName = "\\" + prefix + prefixAndDateSeparator + dateString + "." + extension;

        validateDirectory(tempDirName);
        String filename = tempDirName + baseName;
        filename = FilenameUtils.normalize(filename);
        return filename;
    }

    private void validateDirectory(String tempDirectory) throws ApplicationException {
        Path tempDirPath = Paths.get(tempDirectory);
        if ((!tempDirPath.toFile().exists()) || (!tempDirPath.toFile().isDirectory())) {
            throw new ApplicationException("ENVIRONMENT ERROR: Temp Directory '" + tempDirectory + "' does not exist.");
        }
    }

    public URL getClasspathUrl(String fileName) {
        URL url = Thread.currentThread().getContextClassLoader().getResource(fileName);
        if (url == null) {
            url = ClassLoader.getSystemResource(fileName);
            if (url == null) {
                url = ClassLoader.getSystemClassLoader().getResource(fileName);
            }
        }
        return url;
    }

    public byte[] readFileToByteArray(File file) throws IOException {

        int bytesRead = 0;
        byte[] bytes = null;
        try (FileInputStream fis = new FileInputStream(file);
             Reader r = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            char[] chars = new char[(int) file.length()];
            bytesRead = r.read(chars);

            if (bytesRead == -1) {
                throw new IOException("The file is invalid or not the expected size");
            } else {
                bytes = new String(chars).getBytes(StandardCharsets.UTF_8);
            }
        }
        return bytes;
    }
}
