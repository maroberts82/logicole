package logicole.common.general.util;

import logicole.common.general.exception.FatalProcessingException;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;
//import org.jboss.resteasy.plugins.providers.multipart.InputPart;
//import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;
import javax.ws.rs.core.MultivaluedMap;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class MultiPartFormUtil {

    public int getContentLength(@NotNull MultivaluedMap<String, String> header) {
        String contentLengthStr = header.getFirst("Content-Length");
        int contentLength = 0;
        if(null != contentLengthStr && NumberUtil.canParseInteger(contentLengthStr)){
            contentLength = Integer.parseInt(contentLengthStr);
        }
        return contentLength;
    }

    public String getFileName(@NotNull MultivaluedMap<String, String> header) {

        String[] contentDisposition = header.getFirst("Content-Disposition").split(";");
        String retVal = "unknown";

        for (String filename : contentDisposition) {
            if ((filename.trim().startsWith("filename"))) {
                String[] name = filename.split("=");
                String finalFileName = name[1].trim().replaceAll("\"", "");
                Path path = Paths.get(finalFileName);
                retVal = path.getFileName().toString();
                break;
            }
        }
        return retVal;
    }

    public InputPart getInputPart(MultipartFormDataInput form, String name) {
        Map<String, List<InputPart>> uploadForm = form.getFormDataMap();

        List<InputPart> inputParts = uploadForm.get(name);
        if (inputParts == null || inputParts.size() != 1) {
            throw new FatalProcessingException("One and only one " + name + " can be sent to this method");
        }
        return inputParts.get(0);
    }
}
