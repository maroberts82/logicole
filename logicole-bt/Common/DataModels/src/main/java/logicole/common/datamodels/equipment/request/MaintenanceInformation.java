package logicole.common.datamodels.equipment.request;

import java.util.ArrayList;
import java.util.List;


public class MaintenanceInformation {
    public boolean acceptanceInspection;
    public Float estimatedAnnualServiceCost;
    public String installationRequired;
    public String maintenanceActivity;
    public boolean maintProvidedByContract;
    public boolean maintProvidedByGovtAgency;
    public boolean maintProvidedByOrganization;
    public String maintenanceExplanation;
    public String tmdeRequired;
    public Float totalIncludedInstallationCosts;
    public Float totalOtherInstallationCosts;
    public Float totalLiteratureCosts;
    public List<InstallRequirement> installationRequirements = new ArrayList<>();
    public List<Literature> literature = new ArrayList<>();
}
