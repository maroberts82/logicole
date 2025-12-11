package logicole.common.servers.business;

public abstract class BaseConfigurationManagerFactory<T extends BaseConfigurationManager> {

    public abstract T  buildConfigurationManager();
}
