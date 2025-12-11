export class AuthoritativeAssemblageProductRef {

  public id: string = '';
  public externalReferenceNumber: number;
  public productIdentifier: string;
  public allowanceQuantity: number;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.externalReferenceNumber = obj && obj.externalReferenceNumber || '';
    this.productIdentifier = obj && obj.productIdentifier || '';
    this.allowanceQuantity = obj && obj.allowanceQuantity || '';
  }
}
