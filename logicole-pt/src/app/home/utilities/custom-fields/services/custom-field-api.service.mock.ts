import {Observable, of} from 'rxjs';
import {CustomizableType} from '../../../../models/customizable-type.model';
import {CustomField} from '../../../../models/custom-field.model';

export class CustomFieldApiServiceMock {
  public getCustomFieldTypes(): Observable<string[]> {
    return of([]);
  }

  public getCustomizableTypes(): Observable<CustomizableType[]> {
    return of([]);
  }

  public getAllCustomFields(customizableTypeId: string): Observable<CustomField[]> {
    return of([]);
  }

  public addCustomField(customizableTypeId: string, customField: CustomField): Observable<CustomField> {
    return of(new CustomField());
  }

  public updateCustomField(customizableTypeId: string, customField: CustomField): Observable<CustomField> {
    return of(new CustomField());
  }

  public deleteCustomField(customizableTypeId: string, customField: CustomField): Observable<void> {
    return of();
  }

  public checkIfCustomFieldValuesExist(customizableTypeId: string, customFieldId: string): Observable<boolean> {
    return of(false);
  }

  public checkDuplicateLabel(customizableTypeId: string, label: string): Observable<boolean> {
    return of(false);
  }
}
