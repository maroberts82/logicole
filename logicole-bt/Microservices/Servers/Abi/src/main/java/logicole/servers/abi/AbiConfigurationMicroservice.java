package logicole.servers.abi;

import io.swagger.annotations.ApiOperation;
import logicole.apis.abi.IAbiConfigurationMicroserviceApi;
import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.abi.ABiConfigurationSettings;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.ABiConfigurationManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class AbiConfigurationMicroservice extends Microservice implements IAbiConfigurationMicroserviceApi {
    @Inject
    private ABiConfigurationManager abiConfigurationManager;

    public AbiConfigurationMicroservice() {
        super("ABi Configuration");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiConfigurationManager;
    }

    @Override
    @ApiOperation(value = "Get ABi Configuration Settings.")
    public ABiConfigurationSettings getABiConfigurationSettings() {
        return abiConfigurationManager.getABiConfigurationSettings();
    }

    @Override
    @ApiOperation(value = "Update ABi Configuration Settings.")
    public Boolean updateABiConfigurationSettings(ABiConfigurationSettings settings) {
        return abiConfigurationManager.updateABiConfigurationSettings(settings);
    }

    @Override
    public String getGhxExtractUploadRelativePath() {
        return abiConfigurationManager.getGhxExtractUploadRelativePath();
    }

    @Override
    public String getScriptProExtractUploadRelativePath() {
        return abiConfigurationManager.getScriptProExtractUploadRelativePath();
    }

    @Override
    public String getItemResearchUploadRelativePath() {
        return abiConfigurationManager.getItemResearchUploadRelativePath();
    }

    @Override
    public String getAbiTempDirectory() {
        return abiConfigurationManager.getAbiTempDirectory();
    }

    @Override
    public List<Configuration> getAllConfigurations() {
        return abiConfigurationManager.getAllConfigurations();
    }

    @Override
    public Configuration addUpdateConfiguration(Configuration configuration) {
        return abiConfigurationManager.addUpdateConfiguration(configuration);
    }

    @Override
    public Configuration getConfiguration(String id) {
        return abiConfigurationManager.getConfiguration(id);
    }

    @Override
    public Configuration getConfigurationByName(String name) {
        return abiConfigurationManager.getConfigurationByName(name);
    }

    @Override
    public List<String> getDocumentTypes() {
        return abiConfigurationManager.getDocumentTypes();
    }

}
