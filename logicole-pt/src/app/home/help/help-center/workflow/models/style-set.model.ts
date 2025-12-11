
export class StyleSet {
  public name: string;
  public classname: string;
  public strokeWidth: string;
  public stroke: string;
  public fill: string;
  public color: string;

  constructor(obj?: any) {
    this.name = obj && obj.name || '';
    this.classname = obj && obj.classname || '';
    this.strokeWidth = obj && obj.strokeWidth || '';
    this.stroke = obj && obj.stroke || '';
    this.fill = obj && obj.fill || '';
    this.color = obj && obj.color || '';
  }

}
