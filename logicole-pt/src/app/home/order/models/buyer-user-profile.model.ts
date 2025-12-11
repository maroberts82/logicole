export class BuyerUserProfile {
    public id: string;
    public firstName: string;
    public lastName: string;
    public profileName: string;

    constructor(obj?: any);
    constructor(obj: BuyerUserProfile){
        this.id = obj && obj.id || null;
        this.firstName = obj && obj.firstName || null;
        this.lastName = obj && obj.lastName || null;
        this.profileName = obj && obj.profileName || null;
    }
}
