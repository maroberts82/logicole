package logicole.servers.system.email;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;

@ApplicationScoped
public class InternetAddressUtil {

    public InternetAddress toInternetAddress(String address) throws AddressException {
        return new InternetAddress(address);
    }

    public InternetAddress[] toInternetAddress(List<String> list) throws AddressException {
        List<InternetAddress> addresses = new ArrayList<>();

        for (String item: list) {
            if (item != null && item.length() > 0) {
                InternetAddress address = new InternetAddress(item);
                addresses.add(address);
            }
        }
        return addresses.toArray(new InternetAddress[addresses.size()]);
    }

}
