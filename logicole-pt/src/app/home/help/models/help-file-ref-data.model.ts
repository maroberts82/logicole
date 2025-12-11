
export class HelpFileRefData {
  public name: string;
  public fileExists: boolean;
  public fileRefExists: boolean;

  constructor(name: string, fileExists: boolean, fileRefExists: boolean) {
    this.name = name;
    this.fileExists = fileExists;
    this.fileRefExists = fileRefExists;
  }
}
