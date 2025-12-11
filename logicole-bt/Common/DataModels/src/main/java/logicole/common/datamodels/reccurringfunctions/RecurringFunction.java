package logicole.common.datamodels.reccurringfunctions;

import logicole.common.datamodels.PersistedEntity;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

public class RecurringFunction extends PersistedEntity {
    public String name;
    public Configuration configuration;
    public Status status;
    @BsonIgnore
    public Recurrence recurrence;

    @Override
    public String toString() {
        return "RecurringFunction{" +
                "name='" + name + '\'' +
                ", configuration=" + configuration +
                ", status=" + status +
                '}';
    }

    public static class Configuration {
        public int frequency;
        public int timeout;
        public boolean isEnabled;
        public boolean useMock;
        public long mockDuration;

        public static Configuration createDefaultConfiguration() {
            Configuration configuration = new Configuration();
            configuration.frequency = 60*60*24;
            configuration.timeout = 60*60;
            configuration.isEnabled = false;
            configuration.useMock = true;
            configuration.mockDuration = 60;

            return configuration;
        }

        @Override
        public String toString() {
            return "Configuration{" +
                    "frequency=" + frequency +
                    ", timeout=" + timeout +
                    ", isEnabled=" + isEnabled +
                    ", useMock=" + useMock +
                    ", mockRunDuration=" + mockDuration +
                    '}';
        }
    }

    public static class Status {
        public ERecurringFunctionState state;
        public Date lastStartTime;
        public Date lastStopTime;
        public String runningMachineName;
        public ECompletionStatus lastCompletionStatus;
        public String errorMessage;

        public static Status createDefaultStatus() {
            Status status = new Status();
            status.state = ERecurringFunctionState.Stopped;
            return status;
        }

        @Override
        public String toString() {
            return "Status{" +
                    "state=" + state +
                    ", lastStartTime=" + lastStartTime +
                    ", lastStopTime=" + lastStopTime +
                    ", runningMachineName='" + runningMachineName + '\'' +
                    ", lastCompletionStatus=" + lastCompletionStatus +
                    ", errorMessage='" + errorMessage + '\'' +
                    '}';
        }
    }

    public enum ECompletionStatus {
        Unknown,
        Successfull,
        Error,
        Timeout,
        ManuallyStopped;
    }

    public enum EHealthStatus {
        Unknown,
        Healthy,
        NeedsRestarted,
        NeedsStarted,
        NeedsStopped;
    }

    public static class Recurrence {
        public String serverName;
        public Date lastRunAttempt;
        public ERecurringFunctionAttemptResult lastRunAttemptResult;
        public int frequency;
        public int remainingDelay;
        public boolean isRunning;
    }

    public static enum ERecurringFunctionAttemptResult {
        AlreadyRunning,
        Started,
        FunctionIsDisabled,
        NotTimeYet,
        Error
    }
}
