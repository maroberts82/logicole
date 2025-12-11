import {Modality} from './modality.model';

export class ModalityDTO {
  public modality: Modality = new Modality();
  public nomenclatureIds: string[] = [];
  public consultantIds: string[] = [];
}
