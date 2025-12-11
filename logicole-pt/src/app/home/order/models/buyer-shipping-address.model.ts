export class BuyerShippingAddress {
    public isPrimary: boolean;
    public title: string;
    public line1: string;
    public line2: string;
    public city: string;
    public state: string;
    public zip: string;
    public country: string;

    // PT
    public isMarkedForDelete: boolean = false;

    constructor(obj?: any);
    constructor(obj: BuyerShippingAddress){
        this.isPrimary = obj && obj.isPrimary || false;
        this.title = obj && obj.title || null;
        this.line1 = obj && obj.line1 || null;
        this.line2 = obj && obj.line2 || null;
        this.city = obj && obj.city || null;
        this.state = obj && obj.state || null;
        this.zip = obj && obj.zip || null;
        this.country = obj && obj.country || null;
    }
}
