package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ImageData.ImageData;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstallationTranslationWrapper {
    public ImageData imageData;
    public InstallationWrapper installationWrapper;
}
