import {of} from 'rxjs';

export class AbiFileManagerApiServiceMock {


  public getUploadUrl(uploadType: string): string {
    return 'test';
  }

  public deleteUploadHistory(): any {
    return of();
  }
}
