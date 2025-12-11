import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '../../../../services/core';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '../../../../constants';
import {CustomField} from '../../../../models/custom-field.model';
import {CustomizableType} from '../../../../models/customizable-type.model';

@Injectable({
  providedIn: 'root'
})
export class CustomFieldApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.CUSTOM_FIELD_API, logger, http, authenticationService, loaderService);
  }

  public getCustomFieldTypes(): Observable<string[]> {
    return this.get(`getCustomFieldTypes`);
  }

  public getCustomizableTypes(): Observable<CustomizableType[]> {
    return this.get(`getCustomizableTypes`);
  }

  public getAllCustomFields(customizableTypeId: string): Observable<CustomField[]> {
    return this.get(`getAllCustomFields?customizableTypeId=${customizableTypeId}`);
  }

  public addCustomField(customizableTypeId: string, customField: CustomField): Observable<CustomField> {
    return this.post(`addCustomField?customizableTypeId=${customizableTypeId}`, customField);
  }

  public updateCustomField(customizableTypeId: string, customField: CustomField): Observable<CustomField> {
    return this.post(`updateCustomField?customizableTypeId=${customizableTypeId}`, customField);
  }

  public deleteCustomField(customizableTypeId: string, customField: CustomField): Observable<void> {
    return this.post(`deleteCustomField?customizableTypeId=${customizableTypeId}`, customField);
  }

  public checkIfCustomFieldValuesExist(customizableTypeId: string, customFieldId: string): Observable<boolean> {
    return this.get(`checkIfCustomFieldValuesExist?customizableTypeId=${customizableTypeId}&customFieldId=${customFieldId}`);
  }

  public checkDuplicateLabel(customizableTypeId: string, label: string): Observable<boolean> {
    return this.get(`checkDuplicateLabel?customizableTypeId=${customizableTypeId}&label=${label}`);
  }

}
