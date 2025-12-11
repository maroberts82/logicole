export class AddressStreetPostDirectionCode {
    public id: string;
    public code: string;
    public title: string;

    constructor(obj?: AddressStreetPostDirectionCode) {
        this.id = obj && obj.id || '';
        this.code = obj && obj.code || '';
        this.title = obj && obj.title || '';
    }
}
