export class SellerUserAccount {
    public userId: string;
    public accountNumber: string;

    constructor(obj?: any);
    constructor(obj: SellerUserAccount){
        this.userId = obj && obj.userId || null;
        this.accountNumber = obj && obj.accountNumber || null;
    }
}
