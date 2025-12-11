export class RoomRelatedRecordCounts {

  public assetCount: number = 0;
  public facilityCount: number = 0;
  public floorCount: number = 0;
  public projectCount: number = 0;
  public requirementCount: number = 0;
  public spaceCount: number = 0;
  public workOrderCount: number = 0;

  constructor(obj?: RoomRelatedRecordCounts) {
    this.assetCount = obj && obj.assetCount || 0;
    this.facilityCount = obj && obj.facilityCount || 0;
    this.floorCount = obj && obj.floorCount || 0;
    this.projectCount = obj && obj.projectCount || 0;
    this.requirementCount = obj && obj.requirementCount || 0;
    this.spaceCount = obj && obj.spaceCount || 0;
    this.workOrderCount = obj && obj.workOrderCount || 0;
  }
}

