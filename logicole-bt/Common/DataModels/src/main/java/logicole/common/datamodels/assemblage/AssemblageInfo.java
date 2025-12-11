package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Attachment;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssemblageInfo {

    public AuthoritativeAssemblage authoritativeAssemblage;
    public Assemblage assemblage;
    public List<Assemblage> assemblages = new ArrayList<>();
    public List<String> buildControlNumbers = new ArrayList<>();
    public List<String> assemblageLocations = new ArrayList<>();
    public List<AuthoritativeAssemblage> subAssemblages = new ArrayList<>();
    public List<AssemblageItem> assemblageItems = new ArrayList<>();;
    public List<Attachment> importFiles = new ArrayList<>();
    public boolean regenerateInstance;

    public AllowanceImport allowanceImport;
}
