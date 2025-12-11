package logicole.common.datamodels.help;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ContentPackageEntry {
    public HelpAsset metaData;
    public Map<String, List<PackageFileData>> files = new HashMap<>();

}
