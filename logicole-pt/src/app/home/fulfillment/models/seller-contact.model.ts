import {PhoneNumber} from '@lc-app-models';

export class SellerContact {
    public isDefault: boolean;
    public firstName: string;
    public lastName: string;
    public email: string;
    public phoneNumbers: PhoneNumber[];
    public website: string;

    constructor(obj?: any);
    constructor(obj: SellerContact){
        this.isDefault = obj && obj.isDefault || false;
        this.firstName = obj && obj.firstName || null;
        this.lastName = obj && obj.lastName || null;
        this.email = obj && obj.email || null;
        this.phoneNumbers = obj && obj.phoneNumbers || [];
        this.website = obj && obj.website || null;
    }
}
