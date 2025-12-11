export class MedicalEquipmentMaintenanceProcedureSummary {
  public id: string;
  public procedureTitle: string;
  public versionNumber: number;
  public procedureIdentifier: string;
  public managedByNodeId: string;

  constructor(obj?: MedicalEquipmentMaintenanceProcedureSummary) {
    this.id = obj && obj.id;
    this.procedureTitle = obj && obj.procedureTitle;
    this.versionNumber = obj && obj.versionNumber;
    this.procedureIdentifier = obj && obj.procedureIdentifier;
    this.managedByNodeId = obj && obj.managedByNodeId;
  }
}
