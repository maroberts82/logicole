import {Observable, of} from 'rxjs';
import {Tag} from '../models/tag.model';
import {TagRef} from '../../../../models/tag-ref.model';

export class TagManagementApiServiceMock {
  public addTag(tag: Tag): Observable<Tag> {
    return of(new Tag());
  }

  public deleteTag(tag: Tag): void {
  }

  public getAllTags(): Observable<Array<Tag>> {
    return of([new Tag()]);
  }

  public getTagById(id: string): Observable<Tag> {
    return of(new Tag());
  }

  public getTagRefsForBusinessArea(businessArea: string): Observable<Array<TagRef>> {
    return of([new TagRef()]);
  }

  public updateTag(tag: Tag): Observable<Tag> {
    return of(new Tag());
  }

  public getBusinessAreas(): Observable<Array<string>> {
    return of([]);
  }

  public determineIfRootUser() {
    return of();
  }
}
