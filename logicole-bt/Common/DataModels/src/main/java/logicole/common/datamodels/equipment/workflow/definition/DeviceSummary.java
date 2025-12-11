package logicole.common.datamodels.equipment.workflow.definition;

public class DeviceSummary {
    public String deviceCode;
    public String deviceName;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        DeviceSummary that = (DeviceSummary) o;

        if (!(deviceCode == null && that.deviceCode == null) ||
                deviceCode != null && !deviceCode.equals(that.deviceCode))
            return false;
        if (!(deviceName == null && that.deviceName == null) ||
                (deviceName != null && deviceName.equals(that.deviceName)))
            return false;
        return true;
    }

    @Override
    public int hashCode() {
        int result = deviceCode != null ? deviceCode.hashCode() : 0;
        result = 31 * result + (deviceName != null ? deviceName.hashCode() : 0);
        return result;
    }
}
