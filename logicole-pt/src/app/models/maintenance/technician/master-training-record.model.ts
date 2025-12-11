export class MasterTrainingRecord {
  public id: string;
  public courseNumber: string;
  public courseTitle: string;
  public conductedBy: string;
  public courseLength: string;
  public courseLengthType: string;
  public courseType: string;
  public continuingEducationUnit: string;
  public courseDescription: string;

  constructor(obj?: MasterTrainingRecord) {
    this.id = obj && obj.id;
    this.courseNumber = obj && obj.courseNumber;
    this.courseTitle = obj && obj.courseTitle;
    this.conductedBy = obj && obj.conductedBy;
    this.courseLength = obj && obj.courseLength;
    this.courseLengthType = obj && obj.courseLengthType;
    this.courseType = obj && obj.courseType;
    this.continuingEducationUnit = obj && obj.continuingEducationUnit;
    this.courseDescription = obj && obj.courseDescription;
  }
}
