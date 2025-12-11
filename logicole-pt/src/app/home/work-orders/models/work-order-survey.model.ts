import {UserProfileRef} from '../../../models/user-profile-ref.model';
import {Comment} from './comment.model';

export class WorkOrderSurvey {
  public surveyDate: Date;
  public respondentName: string;
  public rating: string;
  public score: number;
  public comments: Array<Comment>;
  public userProfileRef: UserProfileRef;

  constructor(obj?: any) {
    this.surveyDate = obj && obj.surveyDate;
    this.respondentName = obj && obj.respondentName;
    this.rating = obj && obj.rating;
    this.score = obj && obj.score;
    this.comments = obj && obj.comments || new Array<Comment>();
    this.userProfileRef = obj && obj.userProfileRef || new UserProfileRef();
  }
}

