export class MetroStatisticalAreaRef {
    public id: string;
    public code: string;
    public description: string;
    public hashValue: number;

    constructor(obj?: MetroStatisticalAreaRef) {
        this.id = obj && obj.id || '';
        this.code = obj && obj.code || '';
        this.description = obj && obj.description || '';
        this.hashValue = obj && obj.hashValue || 0;
    }
}
