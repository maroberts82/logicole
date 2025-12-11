package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;

public class DmlssSubmitter implements Serializable {
    private static final long serialVersionUID = 1L;
    public String userId;
    public String firstName;
    public String lastName;
    public String phoneNumber;
    public String email;
    public String dodaac;
    public String serviceCode;
    public String regionCode;
    public DmlssNodeRef nodeRef;
}
