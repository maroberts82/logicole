export class BuyerAddress {
    public isDefault: boolean;
    public title: string;
    public line1: string;
    public line2: string;
    public city: string;
    public state: string;
    public zip: string;
    public pocFirstName: string;
    public pocLastName: string;
    public pocEmail: string;
    public pocPhone: string;

    constructor(obj?: any);
    constructor(obj: BuyerAddress){
        this.isDefault = obj && obj.isDefault || false;
        this.title = obj && obj.title || null;
        this.line1 = obj && obj.line1 || null;
        this.line2 = obj && obj.line2 || null;
        this.city = obj && obj.city || null;
        this.state = obj && obj.state || null;
        this.zip = obj && obj.zip || null;
        this.pocFirstName = obj && obj.pocFirstName || null;
        this.pocLastName = obj && obj.pocLastName || null;
        this.pocEmail = obj && obj.pocEmail || null;
        this.pocPhone = obj && obj.pocPhone || null;
    }
}
