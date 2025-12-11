import {of} from 'rxjs';

export class AllowanceUploadServiceMock {

  constructor() { }

  public getMaxFileSize() {
    return of(0);
  }
}
