import {StyleSet} from './style-set.model';
import {OverlayData} from './overlay-data.model';

export class ElementStateData implements ElementStateData {
  public appliesToKey: string;
  public name: string;
  public showDfltOverlay: boolean = false;
  public elemStyle: StyleSet = null;
  public overlay: OverlayData = null;

  constructor(stateData: any, styleSet: StyleSet, overlay: OverlayData) {
    if (stateData) {
      this.name = stateData.name;
      this.appliesToKey = stateData.appliesTo;
      this.showDfltOverlay = !!(stateData.showDfltOverlay);
      this.overlay = overlay;
      this.setStyleSet(styleSet);
    }
  }

  public setStyleSet(styleSet: StyleSet) {
    this.elemStyle = styleSet;
  }

  public setAppliesToKey(hns: boolean, hs: boolean, nhs: boolean, nhns: boolean) {
    // Doing it this way because TSLint won't allow bitwise operators.
    this.appliesToKey = ((hns) ? '1' : '0') +
      ((hs) ? '1' : '0') +
      ((nhs) ? '1' : '0') +
      ((nhns) ? '1' : '0');
  }

  public appliesToState(key: number): boolean {
    if (!this.appliesToKey || this.appliesToKey.length < 4) {
      this.appliesToKey = '0000';
    }
    return (this.appliesToKey[key] === '1');
  }

  public updateOverlay(overlayData: OverlayData) {
    this.overlay = overlayData;
  }

}
