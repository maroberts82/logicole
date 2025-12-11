import {of} from 'rxjs';
import {AuthoritativeSourceRef} from '../models/authoritative-source-ref';

export class AssetDataManagementServiceMock {

  constructor() {

  }

  public getAllAuthoritativeSourceRefs() {
    const array: AuthoritativeSourceRef[] = [];
    return of(array);
  }

  public getMaxUploadSize() {
    return of();
  }

}
