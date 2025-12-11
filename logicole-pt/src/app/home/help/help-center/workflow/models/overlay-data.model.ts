import {StyleSet} from './style-set.model';

export class OverlayData {
  public styleSet: StyleSet;
  public txt: string;
  public position: string;
  // TODO change spacer to something like adjX, adjY
  public spacer: number;
  public width: number;
  public height: any;

  public top: number;
  public left: number;
  public txtWrapper: string;
  public overlayID: any;

  constructor(obj: any, styleSet: StyleSet) {
    this.styleSet = styleSet;

    this.txt = obj && obj.txt || '';
    this.position = obj && obj.position || 'S';
    this.spacer = obj && obj.spacer || 0;
    this.width = obj && obj.width || 200;
    this.height = obj && obj.height || 100;
  }

  private htRequired(): boolean {
    if (this.position.match(/S/)) {
      return false;
    }
    return true;
  }

  public computeTopLeft(scale: number, bpmnElemWidth: number, bpmnElemHeight: number) {
    if (this.htRequired() && ((this.height === 'auto') || (this.height <= 0) || isNaN(this.height))) {
      // Using a default overlay height of 200.
      this.height = 200;
    }
    const diagramScale = scale;
    const scaleOverlay = (diagramScale > 1);
    const topN = (!scaleOverlay) ? (-this.height - this.spacer) / diagramScale : (-this.height - this.spacer);
    const leftW = (!scaleOverlay) ? (-this.width - this.spacer) / diagramScale : (-this.width - this.spacer);

    const topS = (!scaleOverlay) ? Number(bpmnElemHeight) + Number(this.spacer) / diagramScale : Number(bpmnElemHeight) + Number(this.spacer);
    const leftE = (!scaleOverlay) ? Number(bpmnElemWidth) + Number(this.spacer) / diagramScale : Number(bpmnElemWidth) + Number(this.spacer);

    const deltaWidth = (!scaleOverlay) ? (Number(this.width) + Number(this.spacer)) / diagramScale - Number(bpmnElemWidth) :
      (Number(this.width) + Number(this.spacer) - Number(bpmnElemWidth));
    const deltaHt = (!scaleOverlay) ? (Number(this.height) + Number(this.spacer)) / diagramScale - Number(bpmnElemHeight) :
      (Number(this.height) + Number(this.spacer) - Number(bpmnElemHeight));

    if (this.position === 'NW') {
      this.top = topN;
      this.left = leftW;

    } else if (this.position === 'NNW') {
      this.top = topN;
      this.left = -deltaWidth;

    } else if (this.position === 'N') {
      this.top = topN;
      this.left = -deltaWidth / 2;

    } else if (this.position === 'NNE') {
      this.top = topN;
      this.left = 0;

    } else if (this.position === 'NE') {
      this.top = topN;
      this.left = leftE;

    } else if (this.position === 'ENE') {
      this.top = -deltaHt;
      this.left = leftE;

    } else if (this.position === 'E') {
      this.top = -deltaHt / 2;
      this.left = leftE;

    } else if (this.position === 'ESE') {
      this.top = 0;
      this.left = leftE;

    } else if (this.position === 'SE') {
      this.top = topS;
      this.left = leftE;

    } else if (this.position === 'SSE') {
      this.top = topS;
      this.left = 0;

    } else if (this.position === 'S') {
      this.top = topS;
      this.left = -deltaWidth / 2;

    } else if (this.position === 'SSW') {
      this.top = topS;
      this.left = -deltaWidth;

    } else if (this.position === 'SW') {
      this.top = topS;
      this.left = leftW;

    } else if (this.position === 'WNW') {
      this.top = -deltaHt;
      this.left = leftW;

    } else if (this.position === 'W') {
      this.top = -deltaHt / 2;
      this.left = leftW;

    } else if (this.position === 'WSW') {
      this.top = 0;
      this.left = leftW;

    }
  }

}
