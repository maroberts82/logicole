package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundingNodeConfigChild {
    public String type;
    public String displayLabel;
    public boolean autoGenerate;
    public boolean allowCreate;
    public boolean isTargetEditable;
    public boolean requireTarget;
    public boolean allowCategoryTargets;
    public boolean requireCategoryTargets;
    public boolean lockTargetOnceUsed;
    public boolean hasChildLimit;
    public int childLimit;
    public boolean autoGenerateName;
    public String defaultNamePrefix;
    public List<String> defaultUsageTypes;
    public boolean usageEditable = true;
    public List<FieldConfig> fieldConfig;
    public String defaultNameFormat;
    public String defaultDescriptionFormat;

    public List<FundingNodeConfigChild> children;
    public boolean canZeroTargets;
    public boolean allowRetire;

    public String nameGenerator;
}
