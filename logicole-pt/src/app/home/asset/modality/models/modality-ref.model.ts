export class ModalityRef {
  public id: string;
  public name: string;
  public description: string;

  constructor(obj?: Partial<ModalityRef>) {
    this.id = obj?.id ?? '';
    this.name = obj?.name ?? '';
    this.description = obj?.description ?? '';
  }
}
