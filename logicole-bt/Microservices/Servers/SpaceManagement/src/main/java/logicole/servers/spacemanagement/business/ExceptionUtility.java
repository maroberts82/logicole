package logicole.servers.spacemanagement.business;

public abstract class ExceptionUtility {

    public static String createExceptionErrorMessage(Exception ex) {
        StringBuilder buffer = new StringBuilder();
        buffer.append(ex.getClass().getName());
        buffer.append(" error '");
        buffer.append(ex.getMessage());
        buffer.append("'. ");
        StackTraceElement[] trace = ex.getStackTrace();
        buffer.append("Location:\r\n");
        int frameIndex = 0;
        boolean lookingForLogicoleFrame = true;

        while (lookingForLogicoleFrame) {
            String fullClassName = trace[frameIndex].getClassName();
            String className = fullClassName;
            if (className.contains(".")) {
                String[] parts = className.split("\\.");
                className = parts[parts.length - 1];
            }
            buffer.append("  ");
            buffer.append(className);
            buffer.append(", Method: ");
            buffer.append(trace[frameIndex].getMethodName());
            buffer.append(", Line #");
            buffer.append(trace[frameIndex].getLineNumber());
            if ((fullClassName.contains("logicole")) && (frameIndex > 4)){
                lookingForLogicoleFrame = false;
            } else {
                buffer.append("\r\n");
                frameIndex++;
                if (frameIndex >= trace.length) {
                    lookingForLogicoleFrame = false;
                }
            }
        }
        return buffer.toString();
    }
}
