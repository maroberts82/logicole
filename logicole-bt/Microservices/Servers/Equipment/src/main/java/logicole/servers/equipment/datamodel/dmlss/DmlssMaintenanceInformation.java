package logicole.servers.equipment.datamodel.dmlss;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DmlssMaintenanceInformation implements Serializable {
    private static final long serialVersionUID = 1L;
    public Boolean acceptanceInspection;
    public Float estimatedAnnualServiceCost;
    public String installationRequired;
    public String maintenanceActivity;
    public String maintenanceExplanation;
    public Boolean maintProvidedByContract;
    public Boolean maintProvidedByGovtAgency;
    public Boolean maintProvidedByOrganization;
    public String tmdeRequired;
    public Float totalIncludedInstallationCosts;
    public Float totalOtherInstallationCosts;
    public Float totalLiteratureCosts;
    public List<DmlssInstallRequirement> installationRequirements = new ArrayList<>();
    public List<DmlssLiterature> literature = new ArrayList<>();
}
