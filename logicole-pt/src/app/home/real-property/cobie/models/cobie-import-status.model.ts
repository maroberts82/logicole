import {FacilityRef} from '../../models/facility-ref.model';

export class COBieImportStatus {
  public facilityRef: FacilityRef;
  public cobieFileImportId: string;
  public importFileName: string;
  public uploadDate: Date;
  public processingStatus: string;
}
