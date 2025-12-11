import { CommodityClass } from 'app/home/catalog/models/commodity-class.model';
import { SpecialHandling } from 'app/home/catalog/models/special-handling.model';
import {of} from 'rxjs';

export class CatalogLookupServiceMock {
  public constructor() {
  }

  public getCommodityClasses() {
    const objects: CommodityClass[] = [];
    const data: CommodityClass = {
      id: '6001f89a4908d569f2abcd51',
      name: 'SUPPLY-EXPENDABLE NON-MEDICAL',
      type: 'S',
      milServiceId: '123',
    };
    objects.push(data);
    return of(objects);
  }

  public getCommodityClassRefs() {
    const objects: CommodityClass[] = [];
    const data: CommodityClass = {
      id: '6001f89a4908d569f2abcd51',
      name: 'SUPPLY-EXPENDABLE NON-MEDICAL',
      type: 'S',
      milServiceId: '123',
    };
    objects.push(data);
    return of(objects);
  }

  public getSpecialHandlings() {
    const objects: SpecialHandling[] = [];
    const data: SpecialHandling = {
      id: '60132a0406a4dcd235fd2182',
      code: 'A',
      description: 'Confidential - Formerly Restricted Data',
      dangerousGoodClassNum: 1,
      dangerousGoodSubClassNum: 1.2
    };
    objects.push(data);
    return of(objects);
  }

  public getCollectionData(collectionName: string, collectionQueryObject: string) {
    return of();
  }

}
