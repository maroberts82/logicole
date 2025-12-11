import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '../../../../services/core';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '../../../../constants';
import {Tag} from '../models/tag.model';

@Injectable({
  providedIn: 'root'
})
export class TagManagementApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.TAG_MANAGEMENT_API, logger, http, authenticationService, loaderService);
  }

  public addTag(tag: Tag) {
    return this.post('addTag', tag);
  }

  public deleteTag(tag: Tag) {
    return this.post('deleteTag', tag);
  }

  public getAllTags(businessArea: string) {
    return this.get(`getAllTags?businessArea=${businessArea}`);
  }

  public getTagRefsForBusinessArea(businessArea: string) {
    return this.get(`getTagRefsForBusinessArea?businessArea=${businessArea}`);
  }

  public getTagById(id: string) {
    return this.get(`getTagById?tagId=${id}`);
  }

  public updateTag(tag: Tag) {
    return this.post('updateTag', tag);
  }

  public getBusinessAreas() {
    return this.get(`getBusinessAreas`);
  }

  public determineIfRootUser() {
    return this.get(`determineIfRootUser`);
  }
}
