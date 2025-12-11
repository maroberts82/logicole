package logicole.common.datamodels.help;

import java.util.*;

public class PackageUploadSummary {
    public static final String INPROGRESS = "In-Progress";
    public static final String COMPLETE = "Complete";

    public static final String UPLOAD_CONTENT = "Content Pkg";
    public static final String UPLOAD_CONTEXT_MAPS = "Context Maps";

    public String filename;
    public String uploadKey;
    public String uploadType;
    public String ticket;
    public String appArea;
    public String status;
    public String comment;
    public Date date;
    public String dateTimeStr;
    public Map<String, String> helpContentHash = new HashMap<>();
    public List<String> files = new ArrayList<>();
    public List<String> contextMaps = new ArrayList<>();
    public List<String> exceptions = new ArrayList<>();
}
