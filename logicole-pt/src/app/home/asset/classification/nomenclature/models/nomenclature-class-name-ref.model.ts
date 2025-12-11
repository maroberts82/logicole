export class NomenclatureClassNameRef {
  public id: string = '';
  public code: string ;
  public text: string = '';

  // PT Fields
  public codeText: string;

  constructor(obj?: Partial<NomenclatureClassNameRef>) {
    this.id = obj?.id ?? '';
    this.code = obj?.code ?? '';
    this.text = obj?.text ?? '';
    this.codeText = (obj)
      ? [this.code, this.text].filter(Boolean).join(' - ')
      : '';
  }
}
