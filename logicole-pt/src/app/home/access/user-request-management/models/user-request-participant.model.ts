import {UserProfileRef} from '../../../../models/user-profile-ref.model';
export class UserRequestParticipant {
    public participantType: string;
    public userProfileRef: UserProfileRef;

    constructor(obj?: UserRequestParticipant) {
        this.participantType = obj && obj.participantType || null;
        this.userProfileRef = obj && obj.userProfileRef || new UserProfileRef();
    }
}

