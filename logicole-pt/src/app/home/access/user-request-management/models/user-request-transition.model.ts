export class UserRequestTransition {
  public initiatorFullName: string = '';
  public transitionDate: Date;
  public fromState: string = '';
  public toState: string = '';

  /*Fields for User Request Transitions table*/
  public transitionDateFormatted: string = '';
  public transitionDateFormatForSort: string;
  public transitionDateFormatForCsv: string = '';

  constructor() {
  }
}

