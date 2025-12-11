import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {UtilService} from '../../../../services/util.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';

@Injectable()
export class AbiTaxonomyApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService,
              private utilService: UtilService) {
    super(ApiConstants.ABI_TAXONOMY_API, logger, http, authenticationService, loaderService);
  }

  public getSegments() {
    return this.get('getSegments');
  }

  public getFamilies(segmentId) {
    return this.get(`getFamilies?segmentId=${segmentId}`);
  }

  public getClasses(familyId) {
    return this.get(`getClasses?familyId=${familyId}`);
  }

  public getCommodities(classId) {
    return this.get(`getCommodities?classId=${classId}`);
  }

  public getSegmentHierarchy(segmentId) {
    return this.get(`getSegmentHierarchy?segmentId=${segmentId}`);
  }

  public getTaxonomyLevelDetails(level, levelId) {
    return this.get(`getTaxonomyLevelDetails?level=${level}&levelId=${levelId}`);
  }

  public getTaxonomyLevelDetailsByUnspscCode(unspscCode) {
    return this.get(`getTaxonomyLevelDetailsByUnspscCode?unspscCode=${unspscCode}`);
  }

  public search(startsWithCode: string, titleContains: string) {
    let query = 'search';
    let params: string = '';
    if (!this.utilService.isNullOrEmpty(startsWithCode)) {
      params += 'code=' + startsWithCode;
    }
    if (!this.utilService.isNullOrEmpty(titleContains)) {
      if (params.length > 0) {
        params += '&';
      }
      params += 'title=' + titleContains;
    }
    if (params.length > 0) {
      query = query + '?' + params;
    }
    return this.get(query);
  }

  public getSegmentRecords() {
    return this.get('getSegmentRecords');
  }

  public getFamilyRecords(segmentId: string) {
    return this.get(`getFamilyRecords?segmentId=${segmentId}`);
  }

  public getClassRecords(familyId: string) {
    return this.get(`getClassRecords?familyId=${familyId}`);
  }

  public getCommodityRecords(classId: string) {
    return this.get(`getCommodityRecords?classId=${classId}`);
  }
}
