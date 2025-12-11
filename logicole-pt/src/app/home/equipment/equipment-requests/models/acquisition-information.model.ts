import {ModalityRef} from '../../../asset/modality/models/modality-ref.model';
import {AcquisitionRequirement} from './acquisiition-requirement.model';

export class AcquisitionInformation {
  public acquisitionRequirements: AcquisitionRequirement[];
  public modalityRef: ModalityRef;

  constructor(obj?: any) {
    this.acquisitionRequirements = obj && obj.acquisitionRequirements || [];
    this.modalityRef = obj && obj.modalityRef || null;
  }
}
