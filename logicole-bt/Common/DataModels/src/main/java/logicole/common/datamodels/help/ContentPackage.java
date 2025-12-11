package logicole.common.datamodels.help;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ContentPackage {
    public String createDT;
    public List<ContentPackageEntry> contentList = new ArrayList<>();
}
