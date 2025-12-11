package logicole.common.general.util;

import javax.enterprise.context.ApplicationScoped;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class HashUtil {

    public static int hash(Object... objects){

        if (objects == null)
            return 0;

        int result = 1;

        for (Object element : objects){
            int elementHash = 0;
            if (element != null){
                if (element instanceof Enum<?>){
                    elementHash = ((Enum<?>) element).name().hashCode();
                }else{
                    elementHash = element.hashCode();
                }
            }

            result = 31 * result + elementHash;
        }
        return result;
    }

}
