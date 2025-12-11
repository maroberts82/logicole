package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Custodian extends PersistedEntity implements IReferencedData {
    @LcJsonFormatDate
    public Date departureDate;
    @LcJsonFormatDate
    public Date lastInventoryDate;
    @LcJsonFormatDate
    public Date nextInventoryDate;
    @LcJsonFormatDate
    public Date orientationDate;
    @LcJsonFormatDate
    public Date startDate;


    public String building;
    public String email;
    public String firstName;
    public String lastInventoryMethod;
    public String lastInventoryReason;
    public String lastName;
    public String phoneNumber;
    public String room;
    public String title;

    public ECustodianType custodianType;
    public List<Note> notes = new ArrayList<>();
    public OrganizationRef customerRef;
    public OrganizationRef managedByNodeRef;        // the standard managed-by-Site to manage scoping
    public UserProfileRef profileRef;               // link to AppUserProfile *IF* the person is a LogiCole user

    // Remove after custodian is updated (Business Contacts code replaced w/ custodianRef) in ME detail
    public String custodianId;                      // link to a Contact in "Business Contacts"

    @Override
    @BsonIgnore
    @JsonIgnore
    public CustodianRef getRef() {
        CustodianRef ref = new CustodianRef();
        ref.id = this.getId();
        ref.title = this.title;
        ref.firstName = this.firstName;
        ref.lastName = this.lastName;
        ref.profileRef = this.profileRef;
        ref.email = this.email;
        ref.phoneNumber = this.phoneNumber;
        ref.building = this.building;
        ref.room = this.room;
        return ref;
    }
}
