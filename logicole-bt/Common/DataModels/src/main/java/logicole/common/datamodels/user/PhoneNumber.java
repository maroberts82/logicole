package logicole.common.datamodels.user;

public class PhoneNumber {

    public EPhoneNumberType phoneNumberType;
    public String value;


    @Override
    public String toString() {
        return String.format("%s", this.value);
    }

}
