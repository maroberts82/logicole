import {of} from 'rxjs';

export class AbiSearchAndReplaceManagementApiServiceMock {


  public searchForWordInStagingRecords(searchType: string, searchString: string, matchEntireAttribute: boolean) {
    return of();
  }

  public replaceWordInStagingRecords(searchType: string, oldString: string, newString: string, matchEntireAttribute: boolean) {
    return of();
  }

  public getRecordsInIdList(searchType: string, idList: Array<string>) {
    return of();
  }
}
