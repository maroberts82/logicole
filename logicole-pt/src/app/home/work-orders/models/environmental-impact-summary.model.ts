export class EnvironmentalImpactSummary {

  public airInstallationCompatibleLandUse: string;
  public airQuality: string;
  public biologicalResources: string;
  public culturalResources: string;
  public geologyAndSoils: string;
  public hazardousMaterialWaste: string;
  public safetyOccupationalHealth: string;
  public socioEconomic: string;
  public waterResources: string;
  public other: string;

  constructor(obj?: any) {
    this.airInstallationCompatibleLandUse = obj && obj.airInstallationCompatibleLandUse;
    this.airQuality = obj && obj.airQuality;
    this.biologicalResources = obj && obj.biologicalResources;
    this.culturalResources = obj && obj.culturalResources;
    this.geologyAndSoils = obj && obj.geologyAndSoils;
    this.hazardousMaterialWaste = obj && obj.hazardousMaterialWaste;
    this.safetyOccupationalHealth = obj && obj.safetyOccupationalHealth;
    this.socioEconomic = obj && obj.socioEconomic;
    this.waterResources = obj && obj.waterResources;
    this.other = obj && obj.other;
  }

}
