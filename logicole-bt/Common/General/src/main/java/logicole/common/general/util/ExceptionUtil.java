package logicole.common.general.util;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ExceptionUtil {

    public String getStraceAsString(Throwable t, String searchString) {
        return String.join("/n", getTrace(t, searchString));
    }

    public List<String> getTrace(Throwable t, String searchString) {
        List<String> result = new ArrayList<>();
        result.add(t.getCause().getMessage());
        buildForLevel(t,searchString,result);
        return result;
    }

    private void buildForLevel(Throwable t, String searchString, List<String> result) {
        StackTraceElement[] traces = t.getStackTrace();
        for(StackTraceElement element: traces) {
            String line = element.toString();
            if (line.contains(searchString)) {
                result.add("   at " + line);
            }
        }
        if (t.getCause() != null) {
            result.add("caused by:  " + t.getCause().getMessage() + "/n");
            buildForLevel(t,searchString,result);
        }
    }

}
