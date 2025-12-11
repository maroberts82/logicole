package logicole.common.general.configuration;

public class FileConfiguration {

    public String owner = "Server";
    public String name;
    public String value;

    public FileConfiguration() {}
    public FileConfiguration(String name, String value) {
        this.name = name;
        this.value = value;
    }
}
