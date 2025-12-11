import {of} from 'rxjs';
import {CollectionInfo} from '../models/collection-info.model';

export class AbiCollectionManagerApiServiceMock {

  public abiCollectionList: Array<string>;
  public selectedCollectionName: string;
  public selectedCollectionInfo: CollectionInfo;
  public collectionEditorColumns: any[] = [];
  public collectionData: Array<any>;
  public filteredCollectionData: Array<any>;
  public collectionEditorLastColumnFilters: any;
  public collectionDataRecordCount: number;
  public selectedCollectionRecordId: string;
  public collectionRowBeingEdited: any;
  public addOrEditMode: string;
  public collectionQueryObject: any = null;
  public refreshDataCollections: boolean;


  public getCollectionList(): any {
    return of();
  }

  public getCollectionInfo(collectionName: string): any {
    return of();  }

  public getRecordCountForCollection(collectionName: string): any {
    return of();  }

  public getCollectionData(collectionName: string, collectionQueryObject: string): any {
    return of();  }

  public downloadCollectionData(collectionName: string): any {
    return of();  }

  public deleteCollectionRecord(collectionName: string, recordId: string) {
    return of();  }

  public validateBeforeUpsert(collectionName: string, recordToUpdateJson: string) {
    return of();  }

  public upsertCollectionRecord(collectionName: string, recordToUpdateJson: string) {
    return of();  }
}
