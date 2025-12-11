package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.organization.OrganizationRef;

public class CustomerCustodian {
    public OrganizationRef customerRef = new OrganizationRef();
    public Custodian custodian = new Custodian();

    public CustomerCustodian() { }

    public CustomerCustodian(OrganizationRef customerRef, Custodian custodian) {
        this.customerRef = customerRef;
        this.custodian = custodian;
    }

}
