export class StagingFloorPlanRef {
    public fileManagerId: string = '';

    public uploadDateTime: Date = null;
    public uploadedBy: string = '';
    public uploadedByName: string = '';
    public uploadedFileName: string = '';

    constructor(obj?: StagingFloorPlanRef) {
        this.fileManagerId = obj && obj.fileManagerId || '';
        this.uploadDateTime = obj && obj.uploadDateTime || null;
        this.uploadedBy = obj && obj.uploadedBy || '';
        this.uploadedByName = obj && obj.uploadedByName || '';
        this.uploadedFileName = obj && obj.uploadedFileName || '';
    }
}
