export class WorkflowUser {
    public id: any = '';
    public fullName: string;
    public firstName: string;
    public lastName: string;
    public email: string;

    constructor(obj?: WorkflowUser) {
        this.id = obj && obj.id || null;
        this.fullName = obj && obj.fullName || null;
        this.firstName = obj && obj.firstName || null;
        this.lastName = obj && obj.lastName || null;
        this.email = obj && obj.email || null;
    }
}
