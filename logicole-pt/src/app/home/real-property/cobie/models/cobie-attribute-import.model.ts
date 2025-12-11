import {COBieImportBase} from './cobie-import-base.model';

export class COBieAttributeImport extends COBieImportBase {
  public id: string = '';
  public attributeName: string = '';
  public cobieStageType: string = '';
  public cobieWorksheetName: string = '';
  public cobieWorksheetRowNumber: string = '';
  public attributeValue: string = '';
  public attributeUnitCode: string = '';
  public attributeDescription: string = '';
  public attributeCategoryName: string = '';

  // PT ONLY
  public selected: boolean = false;
  public attributeTypeList: Array<string> = [];

  constructor(obj?: COBieAttributeImport) {
    super(obj);
    this.id = obj && obj.id || '';
    this.attributeName = obj && obj.attributeName || '';
    this.cobieStageType = obj && obj.cobieStageType || '';
    this.cobieWorksheetName = obj && obj.cobieWorksheetName || '';
    this.cobieWorksheetRowNumber = obj && obj.cobieWorksheetRowNumber || '';
    this.attributeValue = obj && obj.attributeValue || '';
    this.attributeUnitCode = obj && obj.attributeUnitCode || '';
    this.attributeDescription = obj && obj.attributeDescription || '';
    this.attributeCategoryName = obj && obj.attributeCategoryName || '';
    this.selected = obj && obj.selected || false;
    this.attributeTypeList = obj && obj.attributeTypeList || [];
  }
}
