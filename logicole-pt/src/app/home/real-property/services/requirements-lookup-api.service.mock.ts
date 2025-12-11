import {Observable, of} from 'rxjs';
import {RequirementCode} from '../requirements/models/requirement-code.model';
import {RequirementType} from '../requirements/models/requirement-type.model';
import {RequirementWorkMethod} from '../requirements/models/requirement-work-method.model';
import {RequirementExecutionMethod} from '../requirements/models/requirement-execution-method.model';
import {RequirementCategory} from '../requirements/models/requirement-category.model';

export class RequirementLookupApiServiceMock {

  constructor() {}

  public getRequirementTypes() {
    return of([]);
  }

  public getRequirementCodes() {
    return of([]);
  }

  public getRequirementPriorities() {
    return of([]);
  }

  public getRequirementCriticalities() {
    return of([]);
  }

  public getRequirementHazardSeverities() {
    return of([]);
  }

  public getRequirementProbabilities() {
    return of([]);
  }

  public getRequirementCategories() {
    return of([]);
  }

  public getAllRequirementCategories() {
    return of([]);
  }

  public getRequirementWorkMethods() {
    return of([]);
  }

  public getRequirementSources() {
    return of([]);
  }

  public getRequirementEstimateSourceTypes() {
    return of([]);
  }

  public getRequirementOverheadTypes() {
    return of([]);
  }

  public getRequirementExecutionMethods() {
    return of([]);
  }

  public getRequirementFundingSources() {
    return of([]);
  }

  public getAllRequirementCodes(){
    return of([]);
  }

  public getAllRequirementTypes(){
    return of([]);
  }

  public getAllRequirementWorkMethods(){
    return of([]);
  }

  public getAllRequirementExecutionMethods(){
    return of([]);
  }

  public createRequirementCategory(requirementCategoryRef: RequirementCategory){
    return of();
  }

  public updateRequirementCategory(requirementCategoryRef: RequirementCategory){
    return of();
  }

  public deleteRequirementCategory(requirementCategoryId: string){
    return of();
  }

  public createRequirementWorkMethod(requirementWorkMethodRef: RequirementWorkMethod){
    return of();
  }

  public updateRequirementWorkMethod(requirementWorkMethodRef: RequirementWorkMethod){
    return of();
  }

  public deleteRequirementWorkMethod(id: string){
    return of();
  }

  public createRequirementType(requirementTypeRef: RequirementType){
    return of();
  }

  public updateRequirementType(requirementTypeRef: RequirementType){
    return of();
  }

  public deleteRequirementType(id: string){
    return of();
  }

  public createRequirementCode(requirementCodeRef: RequirementCode){
    return of();
  }

  public updateRequirementCode(requirementCodeRef: RequirementCode){
    return of();
  }

  public deleteRequirementCode(id: string){
    return of();
  }

  public createRequirementExecutionMethod(requirementExecutionMethod: RequirementExecutionMethod){
    return of();
  }

  public updateRequirementExecutionMethod(requirementExecutionMethod: RequirementExecutionMethod){
    return of();
  }

  public deleteRequirementExecutionMethod(id: string){
    return of();
  }
}
