export class ScheduleRef {
  public id: string;
  public scheduleIdentifier: string;

  constructor(obj?: ScheduleRef) {
    this.id = obj && obj.id;
    this.scheduleIdentifier = obj && obj.scheduleIdentifier;
  }
}
