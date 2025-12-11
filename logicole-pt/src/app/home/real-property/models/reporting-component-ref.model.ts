export class ReportingComponentRef {
    public id: string;
    public code: string;
    public description: string;

    constructor(obj?: ReportingComponentRef) {
        this.id = obj && obj.id || '';
        this.code = obj && obj.code || '';
        this.description = obj && obj.description || '';
    }
}
