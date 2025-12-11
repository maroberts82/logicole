package logicole.common.datamodels.general;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Objects;

public class Address {
    public Boolean isPrimary;
    public String title;
    public String line1;
    public String line2;
    public String city;
    public String state;
    public String zip;
    public String country;

    @JsonIgnore
    @BsonIgnore
    public String getAsSingleLineString() {
        String line = "";
        line = (line1 != null && !line1.trim().equals("")) ? line1 : "";
        line += (line2 != null && !line2.trim().equals("")) ? (line.equals("") ? "" : ", ") + line2 : "";
        line += (city != null && !city.trim().equals("")) ? (line.equals("") ? "" : ", ") + city : "";
        line += (state != null && !state.trim().equals("")) ? (line.equals("") ? "" : ", ") + state : "";
        line += (zip != null && !zip.trim().equals("")) ? (line.equals("") ? "" : (!state.equals("") ? " " : ", ")) + zip : "";
        line += (country != null && !country.trim().equals("")) ? (line.equals("") ? "" : ", ") + country : "";
        return line;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Address address = (Address) o;
        return Objects.equals(isPrimary, address.isPrimary) && Objects.equals(title, address.title) && Objects.equals(line1, address.line1) && Objects.equals(line2, address.line2) && Objects.equals(city, address.city) && Objects.equals(state, address.state) && Objects.equals(zip, address.zip) && Objects.equals(country, address.country);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isPrimary, title, line1, line2, city, state, zip, country);
    }
}
