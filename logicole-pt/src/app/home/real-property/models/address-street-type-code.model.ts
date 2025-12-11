export class AddressStreetTypeCode {
    public id: string;
    public code: string;
    public title: string;

    constructor(obj?: AddressStreetTypeCode) {
        this.id = obj && obj.id || '';
        this.code = obj && obj.code || '';
        this.title = obj && obj.title || '';
    }
}
