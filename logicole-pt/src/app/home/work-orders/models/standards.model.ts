import {RegulatoryComplianceCodeRef} from '../../asset/maintenance-procedures/models/regulatory-compliance-code-ref.model';

export class Standards {
  public standardId: string;
  public regulatoryComplianceCodeRef: RegulatoryComplianceCodeRef;
  public regulatoryComplianceSubject: string;
  public paragraphNumber: string;
  public paragraphText: string;

  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;

  constructor(obj?: Standards) {
    this.standardId = obj && obj.standardId;
    this.regulatoryComplianceCodeRef = obj && obj.regulatoryComplianceCodeRef || new RegulatoryComplianceCodeRef();
    this.regulatoryComplianceSubject = obj && obj.regulatoryComplianceSubject;
    this.paragraphNumber = obj && obj.paragraphNumber;
    this.paragraphText = obj && obj.paragraphText;

    this.isNewRecord = obj && obj.isNewRecord || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }

}
