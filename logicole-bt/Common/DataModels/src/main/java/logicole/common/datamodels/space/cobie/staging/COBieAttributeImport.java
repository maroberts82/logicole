package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieAttributeImport extends COBieImportBase {
    public String attributeName;
    public String cobieStageType;
    public String cobieWorksheetName;
    public String cobieWorksheetRowNumber;
    public String attributeValue;
    public String attributeUnitCode;
    public String attributeDescription;
    public String attributeCategoryName;
    public List<String> diagnostics = new ArrayList<>();
}
