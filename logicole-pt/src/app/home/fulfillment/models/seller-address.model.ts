export class SellerAddress {
    public isPrimary: boolean;
    public line1: string;
    public line2: string;
    public city: string;
    public state: string;
    public zip: string;
    public country: string;

    constructor(obj?: any);
    constructor(obj: SellerAddress){
        this.isPrimary = obj && obj.isPrimary || false;
        this.line1 = obj && obj.line1 || null;
        this.line2 = obj && obj.line2 || null;
        this.city = obj && obj.city || null;
        this.state = obj && obj.state || null;
        this.zip = obj && obj.zip || null;
        this.country = obj && obj.country || null;
    }
}
