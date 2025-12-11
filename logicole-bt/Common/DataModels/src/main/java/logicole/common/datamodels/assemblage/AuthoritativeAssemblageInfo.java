package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthoritativeAssemblageInfo {

    public AuthoritativeAssemblage authoritativeAssemblage;
    public List<AuthoritativeAssemblageProduct> items = new ArrayList<>();
}
