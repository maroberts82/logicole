package logicole.common.datamodels.finance;

    import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
    import logicole.common.datamodels.PersistedEntity;

    import java.util.ArrayList;
    import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RefDataList extends PersistedEntity {
    public boolean isEditable;
    public String collectionName;
    public String description;
    public String module;
    public List<ColumnDefs> columnDefs = new ArrayList<>();
}