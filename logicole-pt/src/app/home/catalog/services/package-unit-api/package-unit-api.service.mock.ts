import {Injectable} from '@angular/core';
import {PackageUnit} from '../../../abi-search/models/package-unit.model';
import {of} from 'rxjs';

@Injectable()
export class PackageUnitApiServiceMock {
  public loadDropDownLists(): void {

  }

  public getPackageUnitList() {
    return of([new PackageUnit()]);
  }

  public getSizeUnitList() {
    return of([new PackageUnit()]);
  }

  public getWeightUnitList() {
    return of([new PackageUnit()]);
  }

}
