package logicole.common.datamodels.sale.seller;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Contact;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SellerLocation extends PersistedEntity {
    public SellerRef sellerRef;
    public String name;
    public Address address;
    public Contact contact;
    public Address alternateAddress;
    public Address remitToAddress;
    public Contact alternateContact;
}
