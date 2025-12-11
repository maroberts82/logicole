package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ContactType", propOrder = {
        "email",
        "name",
        "organization",
        "phone",
        "systemIdentifier"
})
public class ContactType {

    @XmlElement(name = "Email")
    public String email;
    @XmlElement(name = "Name", required = true)
    public String name;
    @XmlElement(name = "Organization", required = true)
    public String organization;
    @XmlElement(name = "Phone", required = true)
    public String phone;
    @XmlElement(name = "SystemIdentifier", required = true)
    public ContactType.SystemIdentifier systemIdentifier;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "governmentSystem",
            "contractorSystem"
    })
    public static class SystemIdentifier {

        @XmlElement(name = "GovernmentSystem")
        public ContactType.SystemIdentifier.GovernmentSystem governmentSystem;
        @XmlElement(name = "ContractorSystem")
        public ContactType.SystemIdentifier.ContractorSystem contractorSystem;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "contractorIdentifier",
                "systemName",
                "systemVersion"
        })
        public static class ContractorSystem {

            @XmlElement(name = "ContractorIdentifier", required = true)
            public String contractorIdentifier;
            @XmlElement(name = "SystemName", required = true)
            public String systemName;
            @XmlElement(name = "SystemVersion", required = true)
            public String systemVersion;
        }


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "administratorDODAAC",
                "ditprNumber",
                "systemApplicationIdentifier"
        })
        public static class GovernmentSystem {

            @XmlElement(name = "AdministratorDODAAC", required = true)
            public String administratorDODAAC;
            @XmlElement(name = "DITPRNumber")
            public String ditprNumber;
            @XmlElement(name = "SystemApplicationIdentifier")
            public ContactType.SystemIdentifier.GovernmentSystem.SystemApplicationIdentifier systemApplicationIdentifier;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "systemName",
                    "systemVersion"
            })
            public static class SystemApplicationIdentifier {

                @XmlElement(name = "SystemName", required = true)
                public String systemName;
                @XmlElement(name = "SystemVersion", required = true)
                public String systemVersion;
            }
        }
    }
}