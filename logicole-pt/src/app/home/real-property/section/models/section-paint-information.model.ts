import {Section} from './section.model';
import {PaintTypeRef} from '../../reference-data/sections-lookup/models/paint-type-ref.model';

export class SectionPaintInformation {
  public sectionId: string = '';
  public paintedInd: boolean = false;
  public paintedYear: string = '';
  public paintTypeRef: PaintTypeRef;
  public remainingPaintLife: number;

  constructor(obj?: Section) {
    this.sectionId = obj && obj.id || '';
    this.paintedInd = obj && obj.paintedInd || false;
    this.paintedYear = obj && obj.paintedYear || '';
    this.paintTypeRef = obj && obj.paintTypeRef || new PaintTypeRef();
    this.remainingPaintLife = obj && obj.remainingPaintLife || 0;
  }
}
