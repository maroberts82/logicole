package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.ArrayList;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ColumnDefs {
    public String  headerName;
    public String  field;
    public String  filterField;
    public String  filter;
    public String  headerTooltip;
    public String  tooltipField;
    public String  pinned;
    public EColumnType  type;
    public Integer minLength;
    public Integer maxLength;
    public boolean isEditable;
    public boolean isRequired;
    public String optionsNameField;
    public List<String> staticOptions = new ArrayList();
}
