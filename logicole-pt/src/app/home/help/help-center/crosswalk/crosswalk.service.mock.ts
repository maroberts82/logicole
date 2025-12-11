import {AssetManager} from '../../models/asset-manager';
import {Crosswalk} from './models/crosswalk.model';
import {take} from 'rxjs/operators';
import {XwImage} from './models/xw-image.model';
import {XwFeature} from './models/xw-feature.model';
import {Subject} from 'rxjs';
import {HelpFileType} from '../../models/help-file-type.enum';


export class CrosswalkServiceMock {

  private currentXwFeatureSource: Subject<XwFeature> = new Subject<XwFeature>();
  private currentXwImageSource: Subject<XwImage> = new Subject<XwImage>();
  private setZoomSource: Subject<number> = new Subject<number>();

  public currentXwFeature$ = this.currentXwFeatureSource.asObservable();
  public currentXwImage$ = this.currentXwImageSource.asObservable();
  public setZoom$ = this.setZoomSource.asObservable();

  constructor() {

  }

  public setCrosswalk(assetMgr: AssetManager, crosswalk: Crosswalk) {
  }

  private preloadImages(assetMgr: AssetManager) {
  }

  public captureImageDimensions(cxImage: XwImage) {
  }

  public setCurrentXwFeature(xwFeature: XwFeature) {
  }

  public setCurrentXwImage(xwImage: XwImage) {
  }

  public setZoom(percentZoom: number) {
  }

  public goToNextXwImage() {
  }

  public goToPrevXwImage() {
  }

  public setXwImageIdx(idx: number) {
  }

}
