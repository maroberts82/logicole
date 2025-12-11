package logicole.servers.communications.utils;

import javax.enterprise.context.ApplicationScoped;
import java.text.DecimalFormat;
import java.util.Arrays;

@ApplicationScoped
public class SequenceUtil {
    public static final String SEQUENCE_NAME_POSTFIX = "_sequence.";
    public static final String UNIQUE_ID_POSTFIX = "_uniqueId";
    public static final String CALL_NUMBER_POSTFIX = "_callNumber";
    public static final int SEQUENCE_LENGTH = 3;

    private SequenceUtil() {
        throw new IllegalStateException("Utility class");
    }

    public static String formattedLongToFixedLengthString(long unformattedNumber, int length) {
        String formattedNum;
        char[] c = new char[length];
        Arrays.fill(c, '0');
        DecimalFormat df = new DecimalFormat(new String(c));
        formattedNum = df.format(unformattedNumber);

        if (formattedNum.length() > length) {
            formattedNum = formattedNum.substring(formattedNum
                    .length() - length);
        }

        return formattedNum;
    }

}
