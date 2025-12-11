package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HttpRetry {
    public TimeUnit timeUnit = TimeUnit.SECONDS;
    public Integer numberOfRetries;
    public Integer percentageIncrease = 0;
    public List<HttpRetryDelay> httpRetryDelays = new ArrayList<>();

    public void calculateRetryDelays() {
        int percentage = percentageIncrease / 100;
        for (int d = 1; d <= numberOfRetries; d++) {
            HttpRetryDelay retry = new HttpRetryDelay();
            int delay = d + (d * percentage);
            switch (timeUnit) {
                case SECONDS:
                    retry.retryDelayMillis = TimeUnit.SECONDS.toMillis(delay);
                    break;
                case MINUTES:
                    retry.retryDelayMillis = TimeUnit.MINUTES.toMillis(delay);
                    break;
                case HOURS:
                    retry.retryDelayMillis = TimeUnit.HOURS.toMillis(delay);
                    break;
                case DAYS:
                    retry.retryDelayMillis = TimeUnit.DAYS.toMillis(delay);
                    break;
                default:
                    retry.retryDelayMillis = TimeUnit.MILLISECONDS.toMillis(delay);
                    break;
            }

            httpRetryDelays.add(retry);
        }
    }
}
