import { Injectable } from '@angular/core';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {Subject} from 'rxjs';
import {HelpFileType} from '../../models/help-file-type.enum';
import {LoggerService} from '@lc-logger-service';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {Crosswalk} from './models/crosswalk.model';
import {AssetManager} from '../../models/asset-manager';
import {take} from 'rxjs/operators';
import {XwFeature} from './models/xw-feature.model';
import {XwImage} from './models/xw-image.model';

@Injectable({
  providedIn: 'root'
})
export class CrosswalkService {

  public helpAssetFormat: HelpAssetFormat;
  public crosswalk: Crosswalk;
  public currentXwFeature: XwFeature;
  public currentXwImage: XwImage;
  public currentXwFeatureIdx: number;
  public currentXwImageIdx: number;
  public hideZoomControl: boolean  = true;

  private currentXwFeatureSource: Subject<XwFeature> = new Subject<XwFeature>();
  private currentXwImageSource: Subject<XwImage> = new Subject<XwImage>();
  private setZoomSource: Subject<number> = new Subject<number>();

  public currentXwFeature$ = this.currentXwFeatureSource.asObservable();
  public currentXwImage$ = this.currentXwImageSource.asObservable();
  public setZoom$ = this.setZoomSource.asObservable();

  constructor(private logger: LoggerService, private helpResourceCacheService: HelpResourceCacheService) {
  }

  public setCrosswalk(assetMgr: AssetManager, crosswalk: Crosswalk) {
    this.crosswalk = crosswalk;
    this.preloadImages(assetMgr);
  }

  private preloadImages(assetMgr: AssetManager) {
    this.crosswalk.xwFeature.forEach((xwFeature) => {
      xwFeature.xwImage.forEach((xwImage) => {
        this.helpResourceCacheService.getFileContentsBase64(assetMgr, this.helpAssetFormat, HelpFileType.IMG, xwImage.imageFilename).pipe(take(1)).subscribe((data) => {
          xwImage.imageBase64 = 'data:image/png;base64,' + data.base64Str;
          this.captureImageDimensions(xwImage);
        });
      });
    });
  }

  public captureImageDimensions(cxImage: XwImage) {
    const img = new Image();
    img.onload = () => {
      if (!img.width || !img.height) {
        this.logger.warn('Unable to determine image width and height for image \'' + cxImage.imageURI + '\'');
      }
      cxImage.imageW = img.width;
      cxImage.imageHt = img.height;
      if (this.currentXwImage && (this.currentXwImage === cxImage)) {
        this.currentXwImage = null;
        this.setCurrentXwImage(cxImage);
      }
    };
    img.src = cxImage.imageBase64;
  }

  public setCurrentXwFeature(xwFeature: XwFeature) {
    this.currentXwFeature = xwFeature;
    this.currentXwFeatureIdx = (xwFeature) ? xwFeature.idx : -1;
    this.currentXwFeatureSource.next(xwFeature);
  }

  public setCurrentXwImage(xwImage: XwImage) {
    this.currentXwImage = xwImage;
    this.currentXwImageIdx = (xwImage) ? xwImage.idx : -1;
    this.currentXwImageSource.next(xwImage);
  }

  public setZoom(percentZoom: number) {
    this.setZoomSource.next(percentZoom);
  }

  public goToNextXwImage() {
    this.setXwImageIdx(this.currentXwImageIdx + 1);
  }

  public goToPrevXwImage() {
    this.setXwImageIdx(this.currentXwImageIdx - 1);
  }

  public setXwImageIdx(idx: number) {
    if (!this.currentXwFeature || (this.currentXwFeature.xwImage.length === 0)) {
      idx = -1;
    } else if (idx < 0) {
      idx = 0;
    } else if (idx >= this.currentXwFeature.xwImage.length) {
      idx = this.currentXwFeature.xwImage.length - 1;
    }
    this.setCurrentXwImage((idx >= 0) ? this.currentXwFeature.xwImage[idx] : null);
  }

}
