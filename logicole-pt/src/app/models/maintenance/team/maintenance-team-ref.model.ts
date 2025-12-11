export class MaintenanceTeamRef {
  public id: string;
  public name: string;

  constructor(obj?: MaintenanceTeamRef) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
  }
}
