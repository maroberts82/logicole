export class UserRequestParticipantDetails {
    public appUserProfileRefId: string;
    public participantType: string;
    public fullName: string;
    public email: string;
    public workPhoneNumber: string;
    public profileName: string;
    public isPrimaryAccessManagerAsString: string;

    constructor(obj?: UserRequestParticipantDetails) {
        this.appUserProfileRefId = obj && obj.appUserProfileRefId || null;
        this.participantType = obj && obj.participantType || null;
        this.fullName = obj && obj.fullName || null;
        this.email = obj && obj.email || null;
        this.workPhoneNumber = obj && obj.workPhoneNumber || null;
        this.profileName = obj && obj.profileName || null;
    }
}
