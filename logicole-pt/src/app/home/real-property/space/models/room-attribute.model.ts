import {AttributeTypeRef} from './attribute-type-ref.model';

export class RoomAttribute {
  public attributeTypeRef: AttributeTypeRef = new AttributeTypeRef();
  public value: string = '';

  // PT only
  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;
  public attributeNameList: Array<{ text: string, value: string }> = [];

  constructor(obj?: RoomAttribute) {
    this.attributeTypeRef = obj && obj.attributeTypeRef || new AttributeTypeRef();
    this.value = obj && obj.value || '';

    this.isNewRecord = obj && obj.isNewRecord || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.attributeNameList = obj && obj.attributeNameList || [];
  }

  public getServerObject(): any {
    const { isNewRecord, isMarkedForDelete, attributeNameList, ...rest } = this;
    return rest;
  }
}
