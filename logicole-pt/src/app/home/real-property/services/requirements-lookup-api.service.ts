import { Injectable } from '@angular/core';
import {HttpClient} from '@angular/common/http';

import {ApiConstants} from '@lc-constants/*';
import {AuthenticationService} from '@lc-services/*';
import {LoggerService} from '@lc-logger-service';
import {ApiService} from '../../../services/api.service';
import {LoaderService} from '../../../services/loader.service';
import {Observable} from 'rxjs';
import {RequirementCategory} from '../requirements/models/requirement-category.model';
import {RequirementWorkMethod} from '../requirements/models/requirement-work-method.model';
import {RequirementType} from '../requirements/models/requirement-type.model';
import {RequirementCode} from '../requirements/models/requirement-code.model';
import {RequirementExecutionMethod} from '../requirements/models/requirement-execution-method.model';
import {FacilitySystemRef} from '../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../asset/maintenance-procedures/models/facility-subsystem-ref.model';

@Injectable({
  providedIn: 'root'
})
export class RequirementLookupApiService extends ApiService {
  public serviceName: string = 'Requirement Lookup Api Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.REQUIREMENTS_LOOKUP_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getRequirementTypes() {
    return this.get('getRequirementTypeRefs');
  }

  public getRequirementClasses(): Observable<string[]> {
    return this.get('getRequirementClasses');
  }

  public getRequirementCodes() {
    return this.get('getRequirementCodeRefs');
  }

  public getRequirementPriorities() {
    return this.get('getRequirementPriorities');
  }

  public getRealPropertyTags() {
    return this.get('getRealPropertyTags');
  }

  public getRequirementCriticalities(): Observable<string[]> {
    return this.get('getRequirementCriticalities');
  }

  public getRequirementHazardSeverities(): Observable<string[]> {
    return this.get('getRequirementHazardSeverities');
  }

  public getRequirementProgramTypes(): Observable<string[]> {
    return this.get('getRequirementProgramTypes');
  }

  public getRequirementProgramDesignStatus(): Observable<string[]> {
    return this.get('getRequirementProgramDesignStatus');
  }

  public getRequirementProbabilities() {
    return this.get('getRequirementProbabilities');
  }

  public getRequirementCategoryRefs() {
    return this.get('getRequirementCategoryRefs');
  }

  public getAllRequirementCategories() {
    return this.get('getRequirementCategories');
  }


  public getRequirementWorkMethods() {
    return this.get('getRequirementWorkMethodRefs');
  }

  public getRequirementSources() {
    return this.get('getRequirementSources');
  }

  public getRequirementEstimateSourceTypes() {
    return this.get('getRequirementEstimateSources');
  }

  public getRequirementOverheadTypes(): Observable<string[]> {
    return this.get('getAllOverheadType');
  }

  public getRequirementExecutionMethods() {
    return this.get('getRequirementExecutionMethodRefs');
  }

  public getRequirementFundingSources() {
    return this.get('getRequirementFundingSourceRefs');
  }

  public getAllRequirementTypes(): Observable<RequirementType[]>{
    return this.get('getRequirementTypes');
  }

  public getAllRequirementWorkMethods(): Observable<RequirementWorkMethod[]>{
    return this.get('getRequirementWorkMethods');
  }

  public getAllRequirementExecutionMethods(): Observable<RequirementExecutionMethod[]>{
    return this.get('getRequirementExecutionMethods');
  }

  public getAllRequirementCodes(): Observable<RequirementCode[]>{
    return this.get('getRequirementCodes');
  }

  public createRequirementCategory(requirementCategory: RequirementCategory): Observable<RequirementCategory> {
    return this.post('createRequirementCategory', requirementCategory);
  }

  public updateRequirementCategory(requirementCategory: RequirementCategory): Observable<RequirementCategory> {
    return this.post('updateRequirementCategory', requirementCategory);
  }

  public deleteRequirementCategory(requirementCategoryId: string){
    return this.get(`deleteRequirementCategory?RequirementCategoryId=${requirementCategoryId}`);
  }

  public createRequirementWorkMethod(requirementWorkMethod: RequirementWorkMethod): Observable<RequirementWorkMethod>{
    return this.post('createRequirementWorkMethod', requirementWorkMethod);
  }

  public updateRequirementWorkMethod(requirementWorkMethod: RequirementWorkMethod): Observable<RequirementWorkMethod>{
    return this.post('updateRequirementWorkMethod', requirementWorkMethod);
  }

  public deleteRequirementWorkMethod(id: string){
    return this.get(`deleteRequirementWorkMethod?RequirementWorkMethodId=${id}`);
  }

  public createRequirementType(requirementType: RequirementType): Observable<RequirementType>{
    return this.post('createRequirementType', requirementType);
  }

  public updateRequirementType(requirementType: RequirementType): Observable<RequirementType>{
    return this.post('updateRequirementType', requirementType);
  }

  public deleteRequirementType(id: string){
    return this.get(`deleteRequirementType?RequirementTypeId=${id}`);
  }

  public createRequirementCode(requirementCode: RequirementCode): Observable<RequirementCode> {
    return this.post('createRequirementCode', requirementCode);
  }

  public updateRequirementCode(requirementCode: RequirementCode): Observable<RequirementCode> {
    return this.post('updateRequirementCode', requirementCode);
  }

  public deleteRequirementCode(id: string){
    return this.get(`deleteRequirementCode?RequirementCodeId=${id}`);
  }

  public createRequirementExecutionMethod(requirementExecutionMethod: RequirementExecutionMethod): Observable<RequirementExecutionMethod>{
    return this.post('createRequirementExecutionMethod', requirementExecutionMethod);
  }

  public updateRequirementExecutionMethod(requirementExecutionMethod: RequirementExecutionMethod): Observable<RequirementExecutionMethod>{
    return this.post('updateRequirementExecutionMethod', requirementExecutionMethod);
  }

  public deleteRequirementExecutionMethod(id: string){
    return this.get(`deleteRequirementExecutionMethod?RequirementExecutionMethodId=${id}`);
  }

  public getFacilitySystemRefs(): Observable<FacilitySystemRef[]> {
    return this.get('getFacilitySystemRefs');
  }

  public getFacilitySubsystemForFacilitySystem(facilitySystemCode: string): Observable<FacilitySubsystemRef[]> {
    return this.get(`getFacilitySubsystemForFacilitySystem?facilitySystemCode=${facilitySystemCode}`);
  }

}
