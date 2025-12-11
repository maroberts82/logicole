import {AllowanceItemImport} from '../models/allowance-item-import.model';
import {AllowanceImport} from '../models/allowance-import.model';
import {Observable, of} from 'rxjs';
import {Assemblage} from '../models/assemblage.model';

export class AllowanceUploadApiServiceMock {

  constructor() { }

  public getMaxFileSize(): Observable<number> {
    return of(0);
  }

  public getAllowanceImports(): Observable<AllowanceImport[]> {
    return of([new AllowanceImport()]);
  }

  public getRelatedAllowanceItemImports(allowanceImportId: string): Observable<AllowanceItemImport[]> {
    return of([new AllowanceItemImport()]);
  }

  public deleteAllowanceImportById(allowanceImportId: string) {
  }

  public deleteAllowanceItemImportById(allowanceItemImportId: string) {
  }

  public processAllowanceImports(assemblages: Assemblage[], allowanceImport: AllowanceImport): Observable<AllowanceImport> {
    return of(new AllowanceImport());
  }

  public updateAllowanceImport(allowanceImport: AllowanceImport): Observable<AllowanceImport>  {
    return of(new AllowanceImport());
  }

  public updateAllowanceItemImport(allowanceItemImport: AllowanceItemImport): Observable<AllowanceItemImport>  {
    return of(new AllowanceItemImport());
  }
}
