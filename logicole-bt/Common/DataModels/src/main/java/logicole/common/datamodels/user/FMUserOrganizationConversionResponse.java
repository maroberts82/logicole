package logicole.common.datamodels.user;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FMUserOrganizationConversionResponse extends PersistedEntity {

    public String userId;
    public String profileName;
    public Date expirationDate;
    public String firstName;
    public String lastName;
    public String email;
    public List<PhoneNumber> phoneNumbers;
    public String pkiDn;
    public OrganizationTypeRef oldNodeTypeRef;
    public OrganizationTypeRef newNodeTypeRef;
    public OrganizationRef oldOrganizationRef;
    public OrganizationRef newOrganizationRef;

    public List<OrganizationRef> oldScopedOrganizationRefs = new ArrayList<>();
    public List<OrganizationRef> newScopedOrganizationRefs = new ArrayList<>();
    public List<String> messages = new ArrayList<>();
    @BsonIgnore
    public String concatenatedMessages;

    public String conversionStatus;


}
