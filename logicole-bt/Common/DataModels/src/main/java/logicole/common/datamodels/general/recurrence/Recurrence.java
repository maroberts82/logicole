package logicole.common.datamodels.general.recurrence;

import java.time.DayOfWeek;
import java.util.List;

public class Recurrence {
    public ERecurrenceType recurrenceType;
    public int recurEvery;
    public List<DayOfWeek> selectedDaysOfWeek;
}
