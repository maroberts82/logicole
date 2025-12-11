package logicole.common.datamodels.dmlss;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

public class DmlssServerRef extends ReferenceObject {
    public String dodaac;
    public String hostname;
    public String ip;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DmlssServerRef that = (DmlssServerRef) o;
        return Objects.equals(dodaac, that.dodaac) && Objects.equals(hostname, that.hostname) && Objects.equals(ip, that.ip);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), dodaac, hostname, ip);
    }
}
