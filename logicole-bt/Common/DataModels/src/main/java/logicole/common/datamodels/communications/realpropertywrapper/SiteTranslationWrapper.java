package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ImageData.ImageData;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SiteTranslationWrapper {
    public ImageData imageData;
    public SiteWrapper siteWrapper;
}
