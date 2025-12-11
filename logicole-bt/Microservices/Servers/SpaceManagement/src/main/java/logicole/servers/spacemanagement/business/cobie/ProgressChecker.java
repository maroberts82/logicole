package logicole.servers.spacemanagement.business.cobie;

public class ProgressChecker {
    public static final int RECORD_PROGRESS_COUNT = 250;

    private int count;

    public ProgressChecker() {
        count = 0;
    }

    public boolean needToReportProgress() {
        boolean needToReportProgress = false;
        int progressCount = count % RECORD_PROGRESS_COUNT;
        if ((progressCount == 0) && (count > 0)) {
            needToReportProgress = true;
        }
        count++;
        return needToReportProgress;
    }

    public int getCount() {
        return count;
    }
}
