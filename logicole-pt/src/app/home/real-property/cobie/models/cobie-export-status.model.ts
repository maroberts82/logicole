import {FacilityRef} from '../../models/facility-ref.model';

export class COBieExportStatus {
  public facilityRef: FacilityRef;
  public cobieFileExportId: string;
  public exportFileName: string;
  public requestDate: Date;
  public processingStatus: string;

}
