package logicole.common.general.util;

import java.time.Duration;
import java.util.Objects;

public class CalendarDaySpan {

    public final long days;
    public final long hours;
    public final long minutes;

    CalendarDaySpan(Duration duration) {
        Objects.requireNonNull(duration);
        days = duration.toDays();
        hours = duration.toHours() % 24;
        minutes = duration.toMinutes() % 60;
    }

}
