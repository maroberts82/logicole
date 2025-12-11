import {Injectable} from '@angular/core';
import {of} from 'rxjs';
import {UnspscRecord} from '../models/unspsc-record.model';

@Injectable()
export class AbiTaxonomyApiServiceMock {

  constructor() {
  }

  public getSegments() {
    return of([new UnspscRecord()]);
  }

  public getFamilies(segmentId) {
    return of([]);
  }

  public getClasses(familyId) {
    return of([]);
  }

  public getCommodities(classId) {
    return of([]);
  }

  public getSegmentHierarchy(segmentId) {
    return of([]);
  }

  public getTaxonomyLevelDetails(level, levelId) {
    return of([]);
  }

  public getTaxonomyLevelDetailsByUnspscCode(unspscCode) {
    return of([]);
  }

  public search(startsWithCode: string, titleContains: string) {
    return of([new UnspscRecord()]);
  }

  public getSegmentRecords() {
    return of([]);
  }

  public getFamilyRecords(segmentId: string) {
    return of([]);
  }

  public getClassRecords(familyId: string) {
    return of([]);
  }

  public getCommodityRecords(classId: string) {
    return of([]);
  }
}
