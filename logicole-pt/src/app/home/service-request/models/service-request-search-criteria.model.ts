import {ServiceRequestSearchScope} from './service-request-search-scope.model';

export class ServiceRequestSearchCriteria {
  public closed: boolean | null;
  public isSurveyCompleted: boolean | null;
  public searchScope: ServiceRequestSearchScope;
}
