export class SectionRef {
  public id: string;
  public sectionName: string;
  public subtype: string;
  public installYear: string;
  public hashValue: number;

  constructor(obj?: SectionRef) {
    this.id = obj && obj.id || null;
    this.sectionName = obj && obj.sectionName || null;
    this.subtype = obj && obj.subtype || null;
    this.installYear = obj && obj.installYear || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
