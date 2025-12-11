import {Observable, of} from 'rxjs';
import {Tag} from '../models/tag.model';
import {TagRef} from '../../../../models/tag-ref.model';

export class TagManagementServiceMock {
  private serviceName: string = 'Tag Management Service';
  public maxRecordCount: number = 500;

  constructor() {
  }

  public addTag(tag: Tag): Observable<Tag> {
    return of(new Tag());
  }

  public deleteTag(tag: Tag): Observable<boolean> {
    return of();
  }

  public getAllTags(): Observable<Tag[]> {
    return of([new Tag()]);
  }

  public getTagRefsForBusinessArea(businessArea: string) {
    return of([new TagRef()]);
  }

  public getTagById(id: string): Observable<Tag> {
    return of(new Tag());
  }

  public updateTag(tag: Tag): Observable<Tag> {
    return of(new Tag());
  }
}
