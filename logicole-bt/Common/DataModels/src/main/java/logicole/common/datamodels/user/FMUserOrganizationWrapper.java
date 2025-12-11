package logicole.common.datamodels.user;

import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationType;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.facility.Facility;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class FMUserOrganizationWrapper {
    public OrganizationType fmServiceType;
    public OrganizationType serviceType;
    public OrganizationType siteType;

    public HashMap<String, OrganizationRef> mappedOrgRefs = new HashMap<>();
    public HashMap<String, String> mappedFMOrgIds = new HashMap<>();
    public List<OrganizationRef> fmNodeRefs = new ArrayList<>();
    public List<OrganizationRef> logisticsNodeRefs = new ArrayList<>();
    public List<Organization> fmOrganizations = new ArrayList<>();
    public List<Site> sites = new ArrayList<>();
    public List<Facility> facilities = new ArrayList<>();
    public List<Installation> installations = new ArrayList<>();
    public List<OrganizationRef> validScopedNodeRefs = new ArrayList<>();


}
