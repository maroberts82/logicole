import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';


@Injectable()
export class AssetAuthoritativeDataApiServiceMock {

  constructor() {
  }

  public getMaxPostSize(): Observable<boolean> {
    return of(true);
  }

  public removeAttachment(fileId: string): Observable<boolean> {
    return of(true);
  }

}
