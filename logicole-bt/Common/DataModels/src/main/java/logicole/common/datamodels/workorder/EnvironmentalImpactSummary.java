package logicole.common.datamodels.workorder;

public class EnvironmentalImpactSummary {
    public EEnvironmentalImpact airInstallationCompatibleLandUse;
    public EEnvironmentalImpact airQuality;
    public EEnvironmentalImpact biologicalResources;
    public EEnvironmentalImpact culturalResources;
    public EEnvironmentalImpact geologyAndSoils;
    public EEnvironmentalImpact hazardousMaterialWaste;
    public EEnvironmentalImpact safetyOccupationalHealth;
    public EEnvironmentalImpact socioEconomic;
    public EEnvironmentalImpact waterResources;
    public EEnvironmentalImpact other;

    public EnvironmentalImpactSummary() {
        this.airInstallationCompatibleLandUse = EEnvironmentalImpact.UNKNOWN;
        this.airQuality = EEnvironmentalImpact.UNKNOWN;
        this.biologicalResources = EEnvironmentalImpact.UNKNOWN;
        this.culturalResources = EEnvironmentalImpact.UNKNOWN;
        this.geologyAndSoils = EEnvironmentalImpact.UNKNOWN;
        this.hazardousMaterialWaste = EEnvironmentalImpact.UNKNOWN;
        this.safetyOccupationalHealth = EEnvironmentalImpact.UNKNOWN;
        this.socioEconomic = EEnvironmentalImpact.UNKNOWN;
        this.waterResources = EEnvironmentalImpact.UNKNOWN;
        this.other = EEnvironmentalImpact.UNKNOWN;
    }

}
