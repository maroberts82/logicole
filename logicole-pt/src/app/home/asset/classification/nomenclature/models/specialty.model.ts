export class Specialty {
  public id: string = '';
  public code: string = '';
  public name: string = '';

  constructor(obj?: Partial<Specialty>) {
    this.id = obj?.id ?? '';
    this.code = obj?.code ?? '';
    this.name = obj?.name ?? '';
  }
}
