import {Injectable} from '@angular/core';
import {AllowanceImport} from '../models/allowance-import.model';
import {AllowanceUploadApiService} from './allowance-upload-api.service';
import {AllowanceItemImport} from '../models/allowance-item-import.model';

@Injectable({
  providedIn: 'root'
})
export class AllowanceUploadService {

  public allAllowanceImports: Array<AllowanceImport> = [];
  public displayedAllowanceImports: Array<AllowanceImport> = [];

  public allAllowanceItemImports: Array<AllowanceItemImport> = [];
  public displayedAllowanceItemImports: Array<AllowanceItemImport> = [];

  constructor(public allowanceUploadApiService: AllowanceUploadApiService) { }

  public getMaxFileSize() {
    return this.allowanceUploadApiService.getMaxFileSize();
  }
}
