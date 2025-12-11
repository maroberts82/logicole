import {Injectable} from '@angular/core';
import {TagManagementApiService} from './tag-management-api.service';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '../../../../services/core';
import {Observable} from 'rxjs';
import {Tag} from '../models/tag.model';
import {SearchInput} from '../../../../models/search-input.model';

@Injectable({
  providedIn: 'root'
})
export class TagManagementService {
  private serviceName: string = 'Tag Management Service';
  public maxRecordCount: number = 500;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private tagManagementApiService: TagManagementApiService) { }

  public addTag(tag: Tag): Observable<Tag> {
    return this.tagManagementApiService.addTag(tag);
  }

  public deleteTag(tag: Tag): Observable<boolean> {
    return this.tagManagementApiService.deleteTag(tag);
  }

  public getAllTags(businessArea: string): Observable<Tag[]> {
    return this.tagManagementApiService.getAllTags(businessArea);
  }

  public getTagRefsForBusinessArea(businessArea: string) {
    return this.tagManagementApiService.getTagRefsForBusinessArea(businessArea);
  }

  public getTagById(id: string): Observable<Tag> {
    return this.tagManagementApiService.getTagById(id);
  }

  public updateTag(tag: Tag): Observable<Tag> {
    return this.tagManagementApiService.updateTag(tag);
  }
}
